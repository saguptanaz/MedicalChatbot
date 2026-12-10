package com.medicalchatbot.controller;

import com.medicalchatbot.entity.ChatMessage;
import com.medicalchatbot.entity.User;
import com.medicalchatbot.repository.ChatMessageRepository;
import com.medicalchatbot.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HistoryController {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    public HistoryController(
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository) {

        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/history")
    public String userHistory(
            Model model,
            HttpSession session) {

        Object sessionUserId =
                session.getAttribute("userId");

        if (sessionUserId == null) {
            return "redirect:/login";
        }

        Long userId;

        try {
            userId = Long.valueOf(
                    sessionUserId.toString()
            );
        } catch (Exception e) {
            session.invalidate();
            return "redirect:/login";
        }

        User user =
                userRepository.findById(userId)
                        .orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<ChatMessage> messages =
                chatMessageRepository
                        .findByUserIdOrderByIdDesc(userId);

        model.addAttribute("user", user);
        model.addAttribute("messages", messages);
        model.addAttribute("adminView", false);

        return "user-history";
    }

    @GetMapping("/admin/history")
    public String adminHistory(Model model) {

        List<User> users =
                userRepository.findAll();

        model.addAttribute("users", users);

        return "history";
    }

    @GetMapping("/admin/history/user/{id}")
    public String adminUserHistory(
            @PathVariable Long id,
            Model model) {

        User user =
                userRepository.findById(id)
                        .orElse(null);

        if (user == null) {
            return "redirect:/admin/history";
        }

        List<ChatMessage> messages =
                chatMessageRepository
                        .findByUserIdOrderByIdDesc(id);

        model.addAttribute("user", user);
        model.addAttribute("messages", messages);
        model.addAttribute("adminView", true);

        return "user-history";
    }

    @GetMapping("/history/delete/{id}")
    public String deleteUserHistory(
            @PathVariable Long id,
            HttpSession session) {

        Object sessionUserId =
                session.getAttribute("userId");

        if (sessionUserId == null) {
            return "redirect:/login";
        }

        Long userId;

        try {
            userId = Long.valueOf(
                    sessionUserId.toString()
            );
        } catch (Exception e) {
            session.invalidate();
            return "redirect:/login";
        }

        ChatMessage message =
                chatMessageRepository
                        .findById(id)
                        .orElse(null);

        if (message != null &&
                message.getUser() != null &&
                message.getUser().getId().equals(userId)) {

            chatMessageRepository.deleteById(id);
        }

        return "redirect:/history";
    }

    @GetMapping("/admin/history/delete/{id}")
    public String deleteAdminHistory(
            @PathVariable Long id) {

        ChatMessage message =
                chatMessageRepository
                        .findById(id)
                        .orElse(null);

        if (message != null) {

            User user = message.getUser();

            chatMessageRepository.deleteById(id);

            if (user != null) {
                return "redirect:/admin/history/user/"
                        + user.getId();
            }
        }

        return "redirect:/admin/history";
    }
}