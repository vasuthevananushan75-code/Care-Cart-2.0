package com.medicare.store.controller;

import com.medicare.store.model.User;
import com.medicare.store.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public String listNotifications(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("notifications", notificationService.getUserNotifications(user.getId()));
        return "store/notifications";
    }

    @GetMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("loggedInUser") != null) {
            notificationService.markAsRead(id);
        }
        return "redirect:/notifications";
    }

    @GetMapping("/delete/{id}")
    public String deleteNotification(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("loggedInUser") != null) {
            notificationService.deleteNotification(id);
        }
        return "redirect:/notifications";
    }
}
