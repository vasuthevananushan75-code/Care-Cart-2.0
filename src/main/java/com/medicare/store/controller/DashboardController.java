package com.medicare.store.controller;

import com.medicare.store.model.User;
import com.medicare.store.repository.MedicineRepository;
import com.medicare.store.repository.OrderRepository;
import com.medicare.store.repository.PrescriptionRepository;
import com.medicare.store.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private MedicineRepository medicineRepository;
    
    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @GetMapping("/admin")
    public String adminDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        long totalUsers = userRepository.count();
        long totalOrders = orderRepository.count();
        long totalMedicines = medicineRepository.count();
        long pendingPrescriptions = prescriptionRepository.findAll().stream()
                .filter(p -> "PENDING".equals(p.getStatus()))
                .count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalMedicines", totalMedicines);
        model.addAttribute("pendingPrescriptions", pendingPrescriptions);

        return "store/admin-dashboard";
    }

    @GetMapping("/user")
    public String userDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("recentOrders", orderRepository.findByUserId(user.getId()));
        model.addAttribute("recentPrescriptions", prescriptionRepository.findByUserId(user.getId()));

        return "store/user-dashboard";
    }
}
