package com.smartparking.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.Entity.ParkingLocation;
import com.smartparking.Service.ParkingLocationService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class ParkingLocationController {

	 private final ParkingLocationService locationService;

	    @PostMapping
	    public ResponseEntity<ApiResponse<ParkingLocation>> addLocation(
	            @RequestParam Long adminId,
	            @RequestBody ParkingLocation location) {

	        ParkingLocation savedLocation =
	                locationService.addLocation(adminId, location);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(savedLocation));
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<ParkingLocation>> getLocationById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(locationService.getLocationById(id)));
	    }

	    @GetMapping
	    public ResponseEntity<ApiResponse<List<ParkingLocation>>> getAllLocations() {

	        return ResponseEntity.ok(
	                ApiResponse.success(locationService.getAllLocations()));
	    }

	    @GetMapping("/active")
	    public ResponseEntity<ApiResponse<List<ParkingLocation>>> getActiveLocations() {

	        return ResponseEntity.ok(
	                ApiResponse.success(locationService.getActiveLocations()));
	    }

	    @GetMapping("/search")
	    public ResponseEntity<ApiResponse<List<ParkingLocation>>> searchLocations(
	            @RequestParam String name) {

	        return ResponseEntity.ok(
	                ApiResponse.success(locationService.searchLocations(name)));
	    }

	    @PutMapping("/{id}")
	    public ResponseEntity<ApiResponse<ParkingLocation>> updateLocation(
	            @PathVariable Long id,
	            @RequestBody ParkingLocation location) {

	        return ResponseEntity.ok(
	                ApiResponse.success(locationService.updateLocation(id, location)));
	    }

	    @PatchMapping("/{id}/status")
	    public ResponseEntity<ApiResponse<String>> changeLocationStatus(
	            @PathVariable Long id,
	            @RequestParam String status) {

	        locationService.changeLocationStatus(id, status);

	        return ResponseEntity.ok(
	                ApiResponse.success("Location status updated successfully"));
	    }
}
