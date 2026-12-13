package com.smartparking.Service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.smartparking.DTO.AuthResponseDTO;
import com.smartparking.Entity.User;
import com.smartparking.Repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepo userRepo;

    public AuthResponseDTO login(String email, String password) {

        // Authenticate user credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));

        // Fetch authenticated user
        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // Generate JWT token
        String token = jwtService.generateToken(
                user.getEmail(), user.getRole());

        return new AuthResponseDTO(
                token,
                user.getEmail(),
                user.getRole(),
                "Bearer"
        );
    }
}
