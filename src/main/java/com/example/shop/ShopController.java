package com.example.shop;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShopController {
    private final ShopService shop;

    public ShopController(ShopService shop) {
        this.shop = shop;
    }

    /** The cart maps product id to quantity and is kept per visitor. */
    @SuppressWarnings("unchecked")
    private Map<Long, Integer> cart(HttpSession session) {
        var cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", shop.products());
        return "shop";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam long id, HttpSession session, RedirectAttributes flash) {
        cart(session).merge(id, 1, Integer::sum);
        flash.addFlashAttribute("message", "Added to cart");
        return "redirect:/";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam long id, HttpSession session) {
        cart(session).remove(id);
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        var lines = shop.lines(cart(session));
        model.addAttribute("lines", lines);
        model.addAttribute("total",
                lines.stream().map(CartLine::total).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "cart";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String customer, @RequestParam String address,
                           HttpSession session, RedirectAttributes flash) {
        var cart = cart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        try {
            long orderId = shop.placeOrder(customer, address, cart);
            cart.clear();
            flash.addFlashAttribute("message", "Order #" + orderId + " placed");
            return "redirect:/";
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("message", e.getMessage());
            return "redirect:/cart";
        }
    }
}
