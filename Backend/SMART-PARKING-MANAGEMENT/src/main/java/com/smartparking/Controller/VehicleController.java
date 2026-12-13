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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.Entity.Vehicle;
import com.smartparking.Service.VehicleService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

	 private final VehicleService vehicleService;

	    @PostMapping
	    public ResponseEntity<ApiResponse<Vehicle>> addVehicle(
	            @RequestParam Long userId,
	            @RequestBody Vehicle vehicle) {

	        Vehicle savedVehicle = vehicleService.addVehicle(userId, vehicle);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(savedVehicle));
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<Vehicle>> getVehicleById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(vehicleService.getVehicleById(id)));
	    }

	    @GetMapping("/user/{userId}")
	    public ResponseEntity<ApiResponse<List<Vehicle>>> getVehiclesByUser(
	            @PathVariable Long userId) {

	        return ResponseEntity.ok(
	                ApiResponse.success(vehicleService.getVehicleByUser(userId)));
	    }

	    @PutMapping("/{id}")
	    public ResponseEntity<ApiResponse<Vehicle>> updateVehicle(
	            @PathVariable Long id,
	            @RequestBody Vehicle vehicle) {

	        return ResponseEntity.ok(
	                ApiResponse.success(vehicleService.updateVehicle(id, vehicle)));
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<ApiResponse<String>> deleteVehicle(
	            @PathVariable Long id) {

	        vehicleService.deleteVehicle(id);

	        return ResponseEntity.ok(
	                ApiResponse.success("Vehicle deleted successfully"));
	    }
}
