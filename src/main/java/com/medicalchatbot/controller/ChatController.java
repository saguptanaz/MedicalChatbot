package com.medicalchatbot.controller;

import com.medicalchatbot.entity.ChatMessage;
import com.medicalchatbot.entity.User;
import com.medicalchatbot.repository.ChatMessageRepository;
import com.medicalchatbot.repository.UserRepository;
import com.medicalchatbot.service.OpenAIService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final OpenAIService openAIService;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    public ChatController(
            OpenAIService openAIService,
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository) {

        this.openAIService = openAIService;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }


    // =========================
    // AI CHAT
    // =========================

    @PostMapping
    public String chat(
            @RequestParam String message,
            HttpSession session) {

        try {

            // Logged-in user ka ID session se lena
            Object sessionUserId =
                    session.getAttribute("userId");

            // User login nahi hai
            if (sessionUserId == null) {
                return "Please login first.";
            }

            Long userId;

            try {
                userId = Long.valueOf(
                        sessionUserId.toString()
                );
            } catch (Exception e) {
                session.invalidate();
                return "Session expired. Please login again.";
            }

            // User ko database se find karna
            User user =
                    userRepository.findById(userId)
                            .orElse(null);

            // User database mein nahi mila
            if (user == null) {
                session.invalidate();
                return "User not found. Please login again.";
            }

            // Empty message check
            if (message == null ||
                    message.trim().isEmpty()) {

                return "Please enter your health question.";
            }

            // Gemini AI response
            String reply =
                    openAIService.getResponse(
                            message.trim()
                    );

            // Chat message create
            ChatMessage chatMessage =
                    new ChatMessage();

            chatMessage.setUserMessage(
                    message.trim()
            );

            chatMessage.setBotResponse(reply);

            // Chat ko logged-in user ke saath connect
            chatMessage.setUser(user);

            // Database mein save
            chatMessageRepository.save(
                    chatMessage
            );

            return reply;

        } catch (Exception e) {

            e.printStackTrace();

            return "Sorry, something went wrong. Please try again.";
        }
    }
}