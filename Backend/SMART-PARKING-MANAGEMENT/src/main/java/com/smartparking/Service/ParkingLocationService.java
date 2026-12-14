package com.smartparking.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.ParkingLocation;
import com.smartparking.Entity.User;
import com.smartparking.Repository.ParkingLocationRepo;
import com.smartparking.Repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ParkingLocationService {
	 private final ParkingLocationRepo locationRepo;
	    private final UserRepo userRepo;

	    // Add Parking Location
	    public ParkingLocation addLocation(Long adminId, ParkingLocation location) {

	        User admin = userRepo.findById(adminId)
	                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

	        if (!"ADMIN".equals(admin.getRole())) {
	            throw new IllegalArgumentException("Only ADMIN users can add parking locations");
	        }

	        validateLocation(location);

	        if (location.getHourlyRate() == null ||
	                location.getHourlyRate().compareTo(BigDecimal.ZERO) <= 0) {
	            throw new IllegalArgumentException("Hourly rate must be greater than zero");
	        }

	        location.setLocationName(location.getLocationName().trim());
	        location.setAddress(location.getAddress().trim());
	        location.setCreatedBy(admin);
	        location.setStatus("ACTIVE");

	        location.setLocationId(null);
	        
	        return locationRepo.save(location);
	    }

	    // Get Location By ID
	    @Transactional(readOnly = true)
	    public ParkingLocation getLocationById(Long locationId) {
	        return locationRepo.findById(locationId)
	                .orElseThrow(() -> new IllegalArgumentException("Location not found"));
	    }

	    // Get All Locations
	    @Transactional(readOnly = true)
	    public List<ParkingLocation> getAllLocations() {
	        return locationRepo.findAll();
	    }

	    // Get Active Locations
	    @Transactional(readOnly = true)
	    public List<ParkingLocation> getActiveLocations() {
	        return locationRepo.findByStatus("ACTIVE");
	    }

	    // Search Active Locations
	    @Transactional(readOnly = true)
	    public List<ParkingLocation> searchLocations(String name) {

	        if (name == null || name.isBlank()) {
	            return getActiveLocations();
	        }

	        return locationRepo.findByLocationNameContainingIgnoreCaseAndStatus(
	                name.trim(), "ACTIVE");
	    }

	    // Update Parking Location
	    public ParkingLocation updateLocation(Long locationId, ParkingLocation updatedLocation) {

	        ParkingLocation location = getLocationById(locationId);

	        validateLocation(updatedLocation);

	        if (updatedLocation.getHourlyRate() == null ||
	                updatedLocation.getHourlyRate().compareTo(BigDecimal.ZERO) <= 0) {
	            throw new IllegalArgumentException("Hourly rate must be greater than zero");
	        }

	        location.setLocationName(updatedLocation.getLocationName().trim());
	        location.setAddress(updatedLocation.getAddress().trim());
	        location.setLatitude(updatedLocation.getLatitude());
	        location.setLongitude(updatedLocation.getLongitude());
	        location.setHourlyRate(updatedLocation.getHourlyRate());

	        return locationRepo.save(location);
	    }

	    // Change Location Status
	    public void changeLocationStatus(Long locationId, String status) {

	        if (status == null ||
	                (!"ACTIVE".equalsIgnoreCase(status) &&
	                 !"INACTIVE".equalsIgnoreCase(status))) {
	            throw new IllegalArgumentException("Status must be ACTIVE or INACTIVE");
	        }

	        ParkingLocation location = getLocationById(locationId);
	        location.setStatus(status.toUpperCase());

	        locationRepo.save(location);
	    }

	    // Validate Location Details
	    private void validateLocation(ParkingLocation location) {

	        if (location == null) {
	            throw new IllegalArgumentException("Location details are required");
	        }

	        if (location.getLocationName() == null ||
	                location.getLocationName().isBlank()) {
	            throw new IllegalArgumentException("Location name is required");
	        }

	        if (location.getAddress() == null ||
	                location.getAddress().isBlank()) {
	            throw new IllegalArgumentException("Address is required");
	        }
	    }
}

