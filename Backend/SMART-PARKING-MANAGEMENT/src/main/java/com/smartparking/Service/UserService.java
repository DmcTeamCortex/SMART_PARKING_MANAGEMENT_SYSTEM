package com.smartparking.Service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.User;
import com.smartparking.Repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(User user) {

        if (user.getFullName() == null || user.getFullName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (user.getPasswordhash() == null || user.getPasswordhash().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String email = user.getEmail().trim().toLowerCase();
        String phone = (user.getPhone() == null || user.getPhone().isBlank())
                ? null : user.getPhone().trim();

        if (userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (phone != null && userRepo.existsByPhone(phone)) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        user.setFullName(user.getFullName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordhash(passwordEncoder.encode(user.getPasswordhash()));

        // Public registration always creates CUSTOMER
        user.setRole("CUSTOMER");

        user.setUserId(null);
        user.setCreatedAt(null);

        return userRepo.save(user);
    }
    
    public User registerAdmin(User user) {

        if (user.getFullName() == null || user.getFullName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (user.getPasswordhash() == null || user.getPasswordhash().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String email = user.getEmail().trim().toLowerCase();

        if (userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        user.setUserId(null);
        user.setCreatedAt(null);
        user.setEmail(email);
        user.setPasswordhash(passwordEncoder.encode(user.getPasswordhash()));
        user.setRole("ADMIN");

        return userRepo.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public User updateUser(Long userId, User updateUser) {

        User user = getUserById(userId);

        if (updateUser.getFullName() == null || updateUser.getFullName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        String phone = (updateUser.getPhone() == null || updateUser.getPhone().isBlank())
                ? null : updateUser.getPhone().trim();

        if (phone != null && !phone.equals(user.getPhone())
                && userRepo.existsByPhone(phone)) {
            throw new IllegalArgumentException("Phone number already in use");
        }

        user.setFullName(updateUser.getFullName().trim());
        user.setPhone(phone);

        return userRepo.save(user);
    }

    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        userRepo.delete(user);
    }
}
