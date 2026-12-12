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
	
	public Vehicle addVehicle(Long userId,Vehicle vehicle) {
		User user=userRepo.findById(userId)
				.orElseThrow(()->new IllegalArgumentException("User Not Found"));
		
		String number=vehicle.getVehicleNumber().trim().toUpperCase();
		if(vehicleRepo.existsByVehicleNumber(number)) {
			throw new IllegalArgumentException("Vehicle Already Registered");
		}
		vehicle.setVehicleNumber(number);
		vehicle.setUser(user);
		return vehicleRepo.save(vehicle);
	}
	
	@Transactional(readOnly=true)
	public Vehicle getVehicleById(Long vehicleId) {
		return vehicleRepo.findById(vehicleId)
				.orElseThrow(()->new IllegalArgumentException("Vehicle Not Found"));
	}
	
	@Transactional(readOnly=true)
	public List<Vehicle> getVehicleByUser(Long userId){
		return vehicleRepo.findByUser_UserId(userId);
	}
	
	public Vehicle updateVehicle(Long vehicleId,Vehicle updatedVehicle) {
		Vehicle vehicle=getVehicleById(vehicleId);
		String number=updatedVehicle.getVehicleNumber().trim().toUpperCase();
		
		if(!number.equals(vehicle.getVehicleNumber()) && vehicleRepo.existsByVehicleNumber(number)) {
			throw new IllegalArgumentException("Vehicle number Already in use");
		}
		vehicle.setVehicleNumber(number);
		vehicle.setVehicleType(updatedVehicle.getVehicleType());
		vehicle.setVehicleName(updatedVehicle.getVehicleName());
		return vehicleRepo.save(vehicle);
	}
	public void deleteVhecile(Long vehicleId) {
		Vehicle vehicle=getVehicleById(vehicleId);
		vehicleRepo.delete(vehicle);
	}
}
