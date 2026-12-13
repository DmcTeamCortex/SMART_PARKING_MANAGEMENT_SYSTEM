package com.smartparking.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.Vehicle;

@Repository
public interface VehicleRepo extends JpaRepository<Vehicle,Long> {
	
	List<Vehicle>findByUser_UserId(Long userId);
	
	boolean existsByVehicleNumber(String vehicleNumber);
	
	List<Vehicle> findByVehicleType(String vehicleType);
	
	Optional<Vehicle> findByVehicleIdAndUser_UserId(Long vehicleId,Long userId);
	
	
	

}
