package com.example.shop;

import java.math.BigDecimal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final JdbcClient db;
    private final ShopService shop;

    public AdminController(JdbcClient db, ShopService shop) {
        this.db = db;
        this.shop = shop;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("products", shop.products());
        return "admin";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name, @RequestParam BigDecimal price, @RequestParam int stock) {
        db.sql("INSERT INTO products (name, price, stock) VALUES (?, ?, ?)")
                .params(name, price, stock).update();
        return "redirect:/admin";
    }

    @PostMapping("/update")
    public String update(@RequestParam long id, @RequestParam String name,
                         @RequestParam BigDecimal price, @RequestParam int stock) {
        db.sql("UPDATE products SET name = ?, price = ?, stock = ? WHERE id = ?")
                .params(name, price, stock, id).update();
        return "redirect:/admin";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam long id, RedirectAttributes flash) {
        try {
            db.sql("DELETE FROM products WHERE id = ?").param(id).update();
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("message", "This product is in past orders. Set its stock to 0 instead.");
        }
        return "redirect:/admin";
    }
}