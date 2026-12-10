
package com.medicalchatbot.controller;

import com.medicalchatbot.entity.User;
import com.medicalchatbot.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    // OTP Verification Page
    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {

        if (session.getAttribute("resetOtp") == null) {
            return "redirect:/forgot-password";
        }

        return "verify-otp";
    }

    // Reset Password Page
    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {

        Boolean verified =
                (Boolean) session.getAttribute("otpVerified");

        if (!Boolean.TRUE.equals(verified)) {
            return "redirect:/forgot-password";
        }

        return "reset-password";
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        Object sessionUserId =
                session.getAttribute("userId");

        if (sessionUserId == null) {
            return "redirect:/login";
        }

        Long userId;

        try {
            userId = Long.valueOf(sessionUserId.toString());
        } catch (Exception e) {
            session.invalidate();
            return "redirect:/login";
        }

        User user = userService.findById(userId);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        // User details available in dashboard
        model.addAttribute("user", user);
        model.addAttribute("userName", user.getName());

        // Keep session details updated
        session.setAttribute("userName", user.getName());
        session.setAttribute("userEmail", user.getEmail());

        return "dashboard";
    }

    // Chat Page
    @GetMapping("/chat")
    public String chatPage(HttpSession session) {

        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }

        return "chat";
    }

    // Symptom Checker Page
    @GetMapping("/symptoms")
    public String symptomsPage(HttpSession session) {

        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }

        return "symptoms";
    }
}
