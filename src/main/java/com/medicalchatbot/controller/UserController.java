
package com.medicalchatbot.controller;

import com.medicalchatbot.entity.User;
import com.medicalchatbot.service.UserService;
import com.medicalchatbot.service.EmailService;

import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.security.SecureRandom;

@Controller
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger =
            LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    public UserController(
            UserService userService,
            EmailService emailService) {

        this.userService = userService;
        this.emailService = emailService;
    }

    // =========================
    // USER REGISTRATION
    // =========================

    @PostMapping("/register")
    public RedirectView register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        String normalizedEmail = email.trim().toLowerCase();

        if (userService.emailExists(normalizedEmail)) {
            return new RedirectView("/register?error=exists");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(password);

        userService.registerUser(user);

        return new RedirectView("/register?success=true");
    }

    // =========================
    // USER LOGIN
    // =========================

    @PostMapping("/login")
    public RedirectView login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session) {

        User user = userService.findByEmail(
                email.trim().toLowerCase()
        );

        if (user != null &&
                userService.checkPassword(
                        password,
                        user.getPassword())) {

            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getName());

            session.setMaxInactiveInterval(30 * 60);

            return new RedirectView("/dashboard");
        }

        return new RedirectView("/login?error=true");
    }

    // =========================
    // FORGOT PASSWORD - SEND OTP
    // =========================

    @PostMapping("/forgot-password")
    public RedirectView sendForgotPasswordOtp(
            @RequestParam String email,
            HttpSession session) {

        String normalizedEmail = email.trim().toLowerCase();

        User user = userService.findByEmail(normalizedEmail);

        if (user == null) {
            return new RedirectView(
                    "/forgot-password?error=notfound"
            );
        }

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1000000)
        );

        try {

            emailService.sendOtp(normalizedEmail, otp);

            session.setAttribute("resetEmail", normalizedEmail);
            session.setAttribute("resetOtp", otp);

            session.setAttribute(
                    "resetOtpExpiry",
                    System.currentTimeMillis() + (5 * 60 * 1000)
            );

            session.removeAttribute("otpVerified");

            // Automatically open Verify OTP page
            return new RedirectView("/verify-otp");

        } catch (Exception e) {

            logger.error("Failed to send password reset OTP", e);

            return new RedirectView(
                    "/forgot-password?error=sendfailed"
            );
        }
    }

    // =========================
    // VERIFY OTP
    // =========================

    @PostMapping("/verify-otp")
    public RedirectView verifyOtp(
            @RequestParam String otp,
            HttpSession session) {

        String savedOtp =
                (String) session.getAttribute("resetOtp");

        Long expiry =
                (Long) session.getAttribute("resetOtpExpiry");

        if (savedOtp == null || expiry == null) {
            return new RedirectView(
                    "/forgot-password?error=expired"
            );
        }

        if (System.currentTimeMillis() > expiry) {

            clearResetSession(session);

            return new RedirectView(
                    "/forgot-password?error=expired"
            );
        }

        if (!savedOtp.equals(otp.trim())) {
            return new RedirectView(
                    "/verify-otp?error=invalidotp"
            );
        }

        session.setAttribute("otpVerified", true);

        session.removeAttribute("resetOtp");
        session.removeAttribute("resetOtpExpiry");

        return new RedirectView("/reset-password");
    }

    // =========================
    // RESET PASSWORD
    // =========================

    @PostMapping("/reset-password")
    public RedirectView resetPassword(
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session) {

        Boolean verified =
                (Boolean) session.getAttribute("otpVerified");

        String email =
                (String) session.getAttribute("resetEmail");

        if (!Boolean.TRUE.equals(verified) || email == null) {

            clearResetSession(session);

            return new RedirectView(
                    "/forgot-password?error=unauthorized"
            );
        }

        if (newPassword == null || newPassword.length() < 8) {

            return new RedirectView(
                    "/reset-password?error=weakpassword"
            );
        }

        if (!newPassword.equals(confirmPassword)) {
            return new RedirectView(
                    "/reset-password?error=mismatch"
            );
        }

        boolean updated = userService.resetPassword(
                email,
                newPassword
        );

        if (!updated) {

            clearResetSession(session);

            return new RedirectView(
                    "/forgot-password?error=failed"
            );
        }

        clearResetSession(session);

        return new RedirectView(
                "/login?passwordReset=success"
        );
    }

    // =========================
    // CLEAR RESET SESSION
    // =========================

    private void clearResetSession(HttpSession session) {

        session.removeAttribute("resetEmail");
        session.removeAttribute("resetOtp");
        session.removeAttribute("resetOtpExpiry");
        session.removeAttribute("otpVerified");
    }

    // =========================
    // LOGOUT
    // =========================

    @GetMapping("/logout")
    public RedirectView logout(HttpSession session) {

        session.invalidate();

        return new RedirectView("/login?logout=true");
    }
}
