package com.example.shop;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** All database work lives here. */
@Service
public class ShopService {
    private final JdbcClient db;

    public ShopService(JdbcClient db) {
        this.db = db;
    }

    public List<Product> products() {
        return db.sql("SELECT * FROM products ORDER BY id").query(Product.class).list();
    }

    public List<CartLine> lines(Map<Long, Integer> cart) {
        return products().stream()
                .filter(p -> cart.containsKey(p.id()))
                .map(p -> new CartLine(p, cart.get(p.id())))
                .toList();
    }

    /** Saves the whole order or nothing at all. */
    @Transactional
    public long placeOrder(String customer, String address, Map<Long, Integer> cart) {
        var key = new GeneratedKeyHolder();
        db.sql("INSERT INTO orders (customer, address) VALUES (?, ?)")
                .params(customer, address)
                .update(key, "id");
        long orderId = key.getKey().longValue();

        for (CartLine line : lines(cart)) {
            Product p = line.product();
            int changed = db.sql("UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?")
                    .params(line.quantity(), p.id(), line.quantity())
                    .update();
            if (changed == 0) {
                throw new IllegalStateException("Not enough stock for " + p.name());
            }
            db.sql("INSERT INTO order_items VALUES (?, ?, ?, ?)")
                    .params(orderId, p.id(), line.quantity(), p.price())
                    .update();
        }
        return orderId;
    }
}
