package com.smartparking.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.ParkingLocation;

@Repository
public interface ParkingLocationRepo extends JpaRepository<ParkingLocation,Long>{
	
	List<ParkingLocation>findByStatus(String status);
	
	List<ParkingLocation>findByCreatedBy_UserId(Long userId);
	
	List<ParkingLocation>findByLocationNameContainingIgnoreCase(String locationName);
	
	List<ParkingLocation> findByLocationNameContainingIgnoreCaseAndStatus(String locationName, String status);
}
