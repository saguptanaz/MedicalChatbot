
package com.medicalchatbot.service;

import com.medicalchatbot.entity.User;
import com.medicalchatbot.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================
    // REGISTER USER
    // =========================

    public User registerUser(User user) {

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    // =========================
    // FIND USER BY EMAIL
    // =========================

    public User findByEmail(String email) {

        return userRepository.findByEmail(email);
    }

    // =========================
    // FIND USER BY ID
    // =========================

    public User findById(Long id) {

        return userRepository.findById(id).orElse(null);
    }

    // =========================
    // CHECK PASSWORD
    // =========================

    public boolean checkPassword(
            String rawPassword,
            String encodedPassword) {

        return passwordEncoder.matches(
                rawPassword,
                encodedPassword
        );
    }

    // =========================
    // SAVE USER
    // =========================

    public User saveUser(User user) {

        return userRepository.save(user);
    }

    // =========================
    // DELETE USER
    // =========================

    public void deleteUser(User user) {

        userRepository.delete(user);
    }

    // =========================
    // CHECK EMAIL EXISTS
    // =========================

    public boolean emailExists(String email) {

        return userRepository.existsByEmail(email);
    }

    // =========================
    // RESET USER PASSWORD
    // =========================

    public boolean resetPassword(
            String email,
            String newPassword) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return false;
        }

        // Encode password using BCrypt
        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        return true;
    }
}
