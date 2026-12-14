package com.smartparking.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.User;
import com.smartparking.Entity.Vehicle;
import com.smartparking.Repository.UserRepo;
import com.smartparking.Repository.VehicleRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {
	  private final VehicleRepo vehicleRepo;
	    private final UserRepo userRepo;

	    public Vehicle addVehicle(Long userId, Vehicle vehicle) {

	        User user = userRepo.findById(userId)
	                .orElseThrow(() -> new IllegalArgumentException("User not found"));

	        if (vehicle.getVehicleNumber() == null ||
	                vehicle.getVehicleNumber().isBlank()) {
	            throw new IllegalArgumentException("Vehicle number is required");
	        }

	        String number = vehicle.getVehicleNumber().trim().toUpperCase();

	        if (vehicleRepo.existsByVehicleNumber(number)) {
	            throw new IllegalArgumentException("Vehicle already registered");
	        }

	        if (vehicle.getVehicleType() == null ||
	                vehicle.getVehicleType().isBlank()) {
	            throw new IllegalArgumentException("Vehicle type is required");
	        }

	        String type = vehicle.getVehicleType().trim().toUpperCase();

	        if (!type.equals("CAR") && !type.equals("BIKE")) {
	            throw new IllegalArgumentException("Vehicle type must be CAR or BIKE");
	        }

	        vehicle.setVehicleId(null);
	        vehicle.setVehicleNumber(number);
	        vehicle.setVehicleType(type);
	        vehicle.setVehicleName(vehicle.getVehicleName());
	        vehicle.setUser(user);
	        vehicle.setStatus("ACTIVE");

	        return vehicleRepo.save(vehicle);
	    }

	    @Transactional(readOnly = true)
	    public Vehicle getVehicleById(Long vehicleId) {
	        return vehicleRepo.findById(vehicleId)
	                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
	    }

	    @Transactional(readOnly = true)
	    public List<Vehicle> getVehicleByUser(Long userId) {
	        return vehicleRepo.findByUser_UserId(userId);
	    }

	    public Vehicle updateVehicle(Long vehicleId, Vehicle updatedVehicle) {

	        Vehicle vehicle = getVehicleById(vehicleId);

	        if (updatedVehicle.getVehicleNumber() == null ||
	                updatedVehicle.getVehicleNumber().isBlank()) {
	            throw new IllegalArgumentException("Vehicle number is required");
	        }

	        String number = updatedVehicle.getVehicleNumber().trim().toUpperCase();

	        if (!number.equals(vehicle.getVehicleNumber()) &&
	                vehicleRepo.existsByVehicleNumber(number)) {
	            throw new IllegalArgumentException("Vehicle number already in use");
	        }

	        if (updatedVehicle.getVehicleType() == null ||
	                updatedVehicle.getVehicleType().isBlank()) {
	            throw new IllegalArgumentException("Vehicle type is required");
	        }

	        String type = updatedVehicle.getVehicleType().trim().toUpperCase();

	        if (!type.equals("CAR") && !type.equals("BIKE")) {
	            throw new IllegalArgumentException("Vehicle type must be CAR or BIKE");
	        }

	        vehicle.setVehicleNumber(number);
	        vehicle.setVehicleType(type);
	        vehicle.setVehicleName(updatedVehicle.getVehicleName());

	        return vehicleRepo.save(vehicle);
	    }

	    public void deleteVehicle(Long vehicleId) {

	        Vehicle vehicle = getVehicleById(vehicleId);

	        if ("INACTIVE".equals(vehicle.getStatus())) {
	            throw new IllegalArgumentException("Vehicle is already inactive");
	        }

	        vehicle.setStatus("INACTIVE");

	        vehicleRepo.save(vehicle);
	    }
}
