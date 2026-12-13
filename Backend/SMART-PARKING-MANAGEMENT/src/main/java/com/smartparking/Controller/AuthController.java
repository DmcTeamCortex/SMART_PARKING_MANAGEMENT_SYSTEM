package com.smartparking.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.DTO.AuthRequestDTO;
import com.smartparking.DTO.AuthResponseDTO;
import com.smartparking.Service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(
            @RequestBody AuthRequestDTO request) {

        AuthResponseDTO response = authService.login(
                request.getEmail(),
                request.getPassword());

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
