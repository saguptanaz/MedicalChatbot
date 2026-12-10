
package com.medicalchatbot.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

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

    // OTP verification page
    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {

        if (session.getAttribute("resetOtp") == null) {
            return "redirect:/forgot-password";
        }

        return "verify-otp";
    }

    // New password page
    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {

        Boolean verified =
                (Boolean) session.getAttribute("otpVerified");

        if (verified == null || !verified) {
            return "redirect:/forgot-password";
        }

        return "reset-password";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/chat")
    public String chatPage() {
        return "chat";
    }

    @GetMapping("/symptoms")
    public String symptomsPage() {
        return "symptoms";
    }
}
