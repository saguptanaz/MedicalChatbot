package com.medicalchatbot.controller;

import com.medicalchatbot.entity.Admin;
import com.medicalchatbot.repository.ChatMessageRepository;
import com.medicalchatbot.repository.UserRepository;
import com.medicalchatbot.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;

    public AdminController(
            AdminService adminService,
            UserRepository userRepository,
            ChatMessageRepository chatMessageRepository) {

        this.adminService = adminService;
        this.userRepository = userRepository;
        this.chatMessageRepository = chatMessageRepository;
    }


    // =========================
    // ADMIN LOGIN PAGE
    // =========================

    @GetMapping("/admin/login")
    public String adminLoginPage() {
        return "admin-login";
    }


    // =========================
    // ADMIN DASHBOARD
    // =========================

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }


    // =========================
    // ADMIN LOGIN
    // =========================

    @PostMapping("/admin/login")
    public RedirectView adminLogin(
            @RequestParam String email,
            @RequestParam String password) {

        Admin admin = adminService.findByEmail(email);

        if (admin != null &&
                adminService.checkPassword(
                        password,
                        admin.getPassword())) {

            return new RedirectView("/admin/dashboard");
        }

        return new RedirectView("/admin/login?error=true");
    }


    // =========================
    // CREATE ADMIN ACCOUNT
    // =========================

    @GetMapping("/admin/create")
    @ResponseBody
    public String createAdmin() {

        Admin admin = new Admin();

        admin.setName("Admin");
        admin.setEmail("admin@medicalchatbot.com");
        admin.setPassword("admin123");

        adminService.registerAdmin(admin);

        return "Admin account created successfully!";
    }


    // =========================
    // MANAGE USERS
    // =========================

    @GetMapping("/admin/users")
    public String manageUsers(Model model) {

        model.addAttribute(
                "users",
                userRepository.findAll()
        );

        return "admin-users";
    }


    // =========================
    // DELETE USER
    // =========================

    @PostMapping("/admin/users/delete/{id}")
    public String deleteUser(
            @PathVariable Long id) {

        userRepository.deleteById(id);

        return "redirect:/admin/users";
    }


    // =========================
    // SYSTEM OVERVIEW
    // =========================

    @GetMapping("/admin/overview")
    public String systemOverview(Model model) {

        long totalUsers =
                userRepository.count();

        long totalChats =
                chatMessageRepository.count();

        model.addAttribute(
                "totalUsers",
                totalUsers
        );

        model.addAttribute(
                "totalChats",
                totalChats
        );

        return "system-overview";
    }
}