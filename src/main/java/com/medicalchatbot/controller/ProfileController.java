package com.medicalchatbot.controller;

import com.medicalchatbot.entity.User;
import com.medicalchatbot.repository.ChatMessageRepository;
import com.medicalchatbot.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class ProfileController {

    private final UserService userService;
    private final ChatMessageRepository chatMessageRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(
            UserService userService,
            ChatMessageRepository chatMessageRepository,
            PasswordEncoder passwordEncoder) {

        this.userService = userService;
        this.chatMessageRepository = chatMessageRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // =========================
    // PROFILE PAGE
    // =========================

    @GetMapping("/profile")
    public String profile(
            HttpSession session,
            Model model) {

        Long userId = getUserId(session);

        if (userId == null) {
            return "redirect:/login";
        }

        User user =
                userService.findById(userId);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute(
                "user",
                user
        );

        return "profile";
    }


    // =========================
    // UPDATE NAME & EMAIL
    // =========================

    @PostMapping("/profile/update")
    public RedirectView updateProfile(
            @RequestParam String name,
            @RequestParam String email,
            HttpSession session) {

        Long userId = getUserId(session);

        if (userId == null) {
            return new RedirectView(
                    "/login"
            );
        }

        User user =
                userService.findById(userId);

        if (user == null) {
            session.invalidate();

            return new RedirectView(
                    "/login"
            );
        }

        try {

            user.setName(name.trim());
            user.setEmail(email.trim());

            userService.saveUser(user);

            // Update session
            session.setAttribute(
                    "userName",
                    user.getName()
            );

            session.setAttribute(
                    "userEmail",
                    user.getEmail()
            );

            return new RedirectView(
                    "/profile?success=profile"
            );

        } catch (Exception e) {

            return new RedirectView(
                    "/profile?error=email"
            );
        }
    }


    // =========================
    // CHANGE PASSWORD
    // =========================

    @PostMapping("/profile/password")
    public RedirectView changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            HttpSession session) {

        Long userId = getUserId(session);

        if (userId == null) {
            return new RedirectView(
                    "/login"
            );
        }

        User user =
                userService.findById(userId);

        if (user == null) {
            session.invalidate();

            return new RedirectView(
                    "/login"
            );
        }


        // Check current password

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword())) {

            return new RedirectView(
                    "/profile?error=password"
            );
        }


        // Save new password

        user.setPassword(
                passwordEncoder.encode(
                        newPassword
                )
        );

        userService.saveUser(user);

        return new RedirectView(
                "/profile?success=password"
        );
    }


    // =========================
    // DELETE ACCOUNT
    // =========================

    @PostMapping("/profile/delete")
    public RedirectView deleteAccount(
            HttpSession session) {

        Long userId = getUserId(session);

        if (userId == null) {
            return new RedirectView(
                    "/login"
            );
        }

        User user =
                userService.findById(userId);

        if (user == null) {
            session.invalidate();

            return new RedirectView(
                    "/login"
            );
        }


        // Delete chat history first

        chatMessageRepository.deleteByUserId(
                userId
        );


        // Delete user

        userService.deleteUser(user);


        // Destroy session

        session.invalidate();

        return new RedirectView(
                "/login?deleted=true"
        );
    }


    // =========================
    // GET USER ID
    // =========================

    private Long getUserId(
            HttpSession session) {

        Object userId =
                session.getAttribute(
                        "userId"
                );

        if (userId == null) {
            return null;
        }

        try {

            return Long.valueOf(
                    userId.toString()
            );

        } catch (Exception e) {

            return null;
        }
    }
}