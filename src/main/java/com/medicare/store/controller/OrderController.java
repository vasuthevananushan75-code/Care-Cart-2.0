package com.medicare.store.controller;

import com.medicare.store.model.Cart;
import com.medicare.store.model.Order;
import com.medicare.store.model.User;
import com.medicare.store.service.CartService;
import com.medicare.store.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private CartService cartService;

    @GetMapping("/checkout")
    public String checkout(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        Cart cart = cartService.getCartForUser(user);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }
        
        model.addAttribute("cart", cart);
        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getMedicine().getPrice().doubleValue() * item.getQuantity())
                .sum();
        model.addAttribute("total", total);
        model.addAttribute("user", user);
        
        return "store/checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@RequestParam String shippingAddress, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        try {
            Order order = orderService.placeOrder(user, shippingAddress);
            redirectAttributes.addFlashAttribute("success", "Order placed successfully! Order ID: #" + order.getId());
            return "redirect:/orders/history";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error placing order: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/history")
    public String orderHistory(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Order> orders = orderService.getUserOrders(user.getId());
        model.addAttribute("orders", orders);
        
        return "store/orders";
    }

    @GetMapping("/admin")
    public String adminOrders(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("isAdmin", true);
        
        return "store/orders";
    }

    @PostMapping("/admin/update-status")
    public String updateStatus(@RequestParam Long orderId, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        orderService.updateOrderStatus(orderId, status);
        redirectAttributes.addFlashAttribute("success", "Order status updated.");
        return "redirect:/orders/admin";
    }
}
