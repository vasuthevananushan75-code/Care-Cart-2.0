package com.medicare.store.controller;

import com.medicare.store.model.Cart;
import com.medicare.store.model.User;
import com.medicare.store.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public String viewCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        Cart cart = cartService.getCartForUser(user);
        model.addAttribute("cart", cart);
        
        // Calculate total
        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getMedicine().getPrice().doubleValue() * item.getQuantity())
                .sum();
        model.addAttribute("total", total);
        
        return "store/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long medicineId, @RequestParam int quantity, 
                            HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            cartService.addToCart(user, medicineId, quantity);
            redirectAttributes.addFlashAttribute("success", "Item added to cart.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medicines";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long itemId, @RequestParam int quantity, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            cartService.updateCartItemQuantity(itemId, quantity);
        }
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String removeItem(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            cartService.removeCartItem(id);
        }
        return "redirect:/cart";
    }
}
