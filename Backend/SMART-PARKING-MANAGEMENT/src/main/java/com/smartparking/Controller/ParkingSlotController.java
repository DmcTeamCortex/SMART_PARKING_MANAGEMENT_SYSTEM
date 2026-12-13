package com.smartparking.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.Entity.ParkingSlot;
import com.smartparking.Service.ParkingSlotService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class ParkingSlotController {

	 private final ParkingSlotService slotService;

	    @PostMapping
	    public ResponseEntity<ApiResponse<ParkingSlot>> addSlot(
	            @RequestParam Long locationId,
	            @RequestParam Long adminId,
	            @RequestBody ParkingSlot slot) {

	        ParkingSlot savedSlot =
	                slotService.addSlot(locationId, adminId, slot);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(savedSlot));
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<ParkingSlot>> getSlotById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(slotService.getSlotById(id)));
	    }

	    @GetMapping("/location/{locationId}")
	    public ResponseEntity<ApiResponse<List<ParkingSlot>>> getSlotsByLocation(
	            @PathVariable Long locationId) {

	        return ResponseEntity.ok(
	                ApiResponse.success(slotService.getSlotsByLocation(locationId)));
	    }

	    @GetMapping("/available")
	    public ResponseEntity<ApiResponse<List<ParkingSlot>>> getAvailableSlots(
	            @RequestParam Long locationId,
	            @RequestParam LocalDateTime startTime,
	            @RequestParam LocalDateTime endTime,
	            @RequestParam(required = false) String vehicleType) {

	        return ResponseEntity.ok(
	                ApiResponse.success(
	                        slotService.getAvailableSlots(
	                                locationId, vehicleType, endTime, startTime)));
	    }

	    @PatchMapping("/{id}/status")
	    public ResponseEntity<ApiResponse<String>> updateSlotStatus(
	            @PathVariable Long id,
	            @RequestParam String status) {

	        slotService.updateSlotStatus(id, status);

	        return ResponseEntity.ok(
	                ApiResponse.success("Slot status updated successfully"));
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<ApiResponse<String>> deleteSlot(
	            @PathVariable Long id) {

	        slotService.deleteSlot(id);

	        return ResponseEntity.ok(
	                ApiResponse.success("Slot deactivated successfully"));
	    }
}
