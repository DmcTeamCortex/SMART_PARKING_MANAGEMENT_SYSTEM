package com.smartparking.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="user_id")
	private Long userId;
    
    @Column(name = "full_name", length = 100, nullable = false)
	private String fullName;
    
    @Column(name = "email", length = 100, nullable = false, unique = true)
	private String email;
    
    @Column(name = "phone", length = 15, unique = true)
	private String phone;
    
    @Column(name = "password_hash", length = 255, nullable = false)
	private String passwordhash;
    
    @Column(name = "role", length = 20, nullable = false)
	private String role ="CUSTOMER";
    
    @Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;
}
