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
	private PasswordEncoder passwordEncoder;
	
	public User refisterUser(User user) {
		String email=user.getEmail().trim().toLowerCase();
		String phone=(user.getPhone()==null || user.getPhone().isBlank()) ? null:user.getPhone().trim();
		
		if(userRepo.existsByEmail(email)) {
			throw new IllegalArgumentException("Email Already Registerd");
		}
		if(phone!=null && userRepo.existsByPhone(phone)) {
			throw new IllegalArgumentException("Phone number Already Registerd");
		}
		
		user.setEmail(email);
		user.setPhone(phone);
		user.setPasswordhash(passwordEncoder.encode(user.getPasswordhash()));
		user.setRole("CUSTOMER");
		
		return userRepo.save(user);
	}
	@Transactional(readOnly=true)
	public User getUserById(Long userId) {
		return userRepo.findById(userId)
				.orElseThrow(()->new IllegalArgumentException("User not Found"));
	}
	@Transactional(readOnly=true)
	public User getUserByEmail(String email) {
		return userRepo.findByEmail(email.trim().toLowerCase())
				.orElseThrow(()->new IllegalArgumentException("User not Found"));
	}
	
	@Transactional(readOnly=true)
	public List<User> getAllUsers(){
		return userRepo.findAll();
	}
	
	public User updateUser(Long userId,User updateUser) {
		User user=getUserById(userId);
		
		String phone=(updateUser.getPhone()==null || updateUser.getPhone().isBlank())
				?null:updateUser.getPhone().trim();
		
		if(phone!=null && !phone.equals(user.getPhone()) && userRepo.existsByPhone(phone)) {
			throw new IllegalArgumentException("Phone number already in use");
		}
		
		user.setFullName(updateUser.getFullName());
		user.setPhone(phone);
		return userRepo.save(user);
	}
	public void deleteUser(Long userId) {
		User user=getUserById(userId);
		userRepo.delete(user);
	}
}
