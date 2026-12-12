package com.smartparking.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.User;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {
	
	Optional<User> findByEmail(String email);
	
	Optional<User> findByPhone(String phone);
	
	boolean existsByEmail(String email);
	
	boolean existsByPhone(String phone);
}
