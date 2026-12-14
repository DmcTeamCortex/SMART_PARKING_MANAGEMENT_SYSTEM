package com.smartparking.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="vehicles")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vehicle {
    
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="vehicle_id")
	private Long vehicleId;
	
	@ManyToOne
	@JoinColumn(name="user_id",nullable=false)
	private User user;
	
	@Column(name = "vehicle_number", length = 20, nullable = false, unique = true)
	private String vehicleNumber;
	
	@Column(name = "vehicle_type", length = 30, nullable = false)
	private String vehicleType;
	
	 @Column(name = "vehicle_name", length = 50)
	private String vehicleName;
	 
	 @Column(name = "status", length = 20)
	 private String status = "ACTIVE";
}
