package com.medicare.store.controller;

import com.medicare.store.model.User;
import com.medicare.store.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/admin")
    public String listPayments(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        model.addAttribute("payments", paymentService.getAllPayments());
        return "store/payments";
    }

    @PostMapping("/admin/update-status")
    public String updateStatus(@RequestParam Long paymentId, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        paymentService.updatePaymentStatus(paymentId, status);
        redirectAttributes.addFlashAttribute("success", "Payment status updated.");
        return "redirect:/payments/admin";
    }
}
