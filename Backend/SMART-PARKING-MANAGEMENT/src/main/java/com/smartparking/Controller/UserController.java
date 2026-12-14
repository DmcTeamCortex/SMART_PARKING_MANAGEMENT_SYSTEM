package com.smartparking.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.DTO.UserResponseDTO;
import com.smartparking.Entity.User;
import com.smartparking.Service.UserService;

import org.springframework.web.bind.annotation.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	  private final UserService userService;

	    private UserResponseDTO convertToDTO(User user) {
	        return new UserResponseDTO(
	                user.getUserId(),
	                user.getFullName(),
	                user.getEmail(),
	                user.getPhone(),
	                user.getRole()
	        );
	    }

	    // Register User
	    @PostMapping("/register")
	    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(
	            @RequestBody User user) {

	        User savedUser = userService.registerUser(user);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(convertToDTO(savedUser)));
	    }
	    
	    @PostMapping("/admin")
	    public ResponseEntity<ApiResponse<User>> registerAdmin(
	            @RequestBody User user) {

	        User savedUser = userService.registerAdmin(user);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(savedUser));
	    }

	    // Get User By ID
	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(convertToDTO(userService.getUserById(id)))
	        );
	    }

	    // Get User By Email
	    @GetMapping("/email/{email}")
	    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByEmail(
	            @PathVariable String email) {

	        return ResponseEntity.ok(
	                ApiResponse.success(convertToDTO(userService.getUserByEmail(email)))
	        );
	    }

	    // Get All Users
	    @GetMapping
	    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {

	        List<UserResponseDTO> users = userService.getAllUsers()
	                .stream()
	                .map(this::convertToDTO)
	                .toList();

	        return ResponseEntity.ok(ApiResponse.success(users));
	    }

	    // Update User
	    @PutMapping("/{id}")
	    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(
	            @PathVariable Long id,
	            @RequestBody User user) {

	        User updatedUser = userService.updateUser(id, user);

	        return ResponseEntity.ok(
	                ApiResponse.success(convertToDTO(updatedUser))
	        );
	    }

	    // Delete User
	    @DeleteMapping("/{id}")
	    public ResponseEntity<ApiResponse<String>> deleteUser(
	            @PathVariable Long id) {

	        userService.deleteUser(id);

	        return ResponseEntity.ok(
	                ApiResponse.success("User deleted successfully")
	        );
	    }
}
