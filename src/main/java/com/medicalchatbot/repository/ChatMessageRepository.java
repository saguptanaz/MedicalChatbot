package com.medicalchatbot.repository;

import com.medicalchatbot.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    // Admin ke liye saare chats
    List<ChatMessage> findAllByOrderByIdDesc();

    // Logged-in user ke apne chats
    List<ChatMessage> findByUserIdOrderByIdDesc(Long userId);

    // User account delete hone par uske saare chats delete
    void deleteByUserId(Long userId);
}