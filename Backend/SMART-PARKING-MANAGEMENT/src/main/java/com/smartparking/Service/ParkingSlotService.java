package com.smartparking.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.ParkingLocation;
import com.smartparking.Entity.ParkingSlot;
import com.smartparking.Entity.User;
import com.smartparking.Repository.ParkingLocationRepo;
import com.smartparking.Repository.ParkingSlotRepo;
import com.smartparking.Repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ParkingSlotService {
	private static final List<String> ALLOWED_STATUSES =
            List.of("ACTIVE", "INACTIVE", "MAINTENANCE");

    private static final List<String> ALLOWED_VEHICLE_TYPES =
            List.of("CAR", "BIKE");

    private final ParkingSlotRepo slotRepo;
    private final ParkingLocationRepo locationRepo;
    private final UserRepo userRepo;

    // Add Parking Slot
    public ParkingSlot addSlot(Long locationId, Long adminId, ParkingSlot slot) {

        if (slot == null) {
            throw new IllegalArgumentException("Slot details are required");
        }

        ParkingLocation location = locationRepo.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found"));

        User admin = userRepo.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException("Only ADMIN users can add parking slots");
        }

        if (!"ACTIVE".equals(location.getStatus())) {
            throw new IllegalArgumentException("Cannot add slots to an inactive location");
        }

        if (slot.getSlotNumber() == null || slot.getSlotNumber().isBlank()) {
            throw new IllegalArgumentException("Slot number is required");
        }

        String normalizedSlotNumber = slot.getSlotNumber().trim().toUpperCase();

        if (slotRepo.findByLocation_LocationIdAndSlotNumber(
                locationId, normalizedSlotNumber).isPresent()) {
            throw new IllegalArgumentException("Slot number already exists at this location");
        }

        if (slot.getVehicleType() == null || slot.getVehicleType().isBlank()) {
            throw new IllegalArgumentException("Vehicle type is required");
        }

        String normalizedVehicle = slot.getVehicleType().trim().toUpperCase();

        if (!ALLOWED_VEHICLE_TYPES.contains(normalizedVehicle)) {
            throw new IllegalArgumentException("Vehicle type must be CAR or BIKE");
        }

        slot.setSlotNumber(normalizedSlotNumber);
        slot.setVehicleType(normalizedVehicle);
        slot.setLocation(location);
        slot.setCreatedBy(admin);
        slot.setStatus("ACTIVE");
        
        slot.setSlotId(null);

        return slotRepo.save(slot);
    }

    // Get Slot By ID
    @Transactional(readOnly = true)
    public ParkingSlot getSlotById(Long slotId) {
        return slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
    }

    // Get Slots By Location
    @Transactional(readOnly = true)
    public List<ParkingSlot> getSlotsByLocation(Long locationId) {
        return slotRepo.findByLocation_LocationId(locationId);
    }

    // Get Available Slots
    @Transactional(readOnly = true)
    public List<ParkingSlot> getAvailableSlots(
            Long locationId,
            String vehicleType,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Invalid booking time range");
        }

        String normalizedVehicleType = null;

        if (vehicleType != null && !vehicleType.isBlank()) {
            normalizedVehicleType = vehicleType.trim().toUpperCase();

            if (!ALLOWED_VEHICLE_TYPES.contains(normalizedVehicleType)) {
                throw new IllegalArgumentException("Vehicle type must be CAR or BIKE");
            }
        }

        return slotRepo.findAvailableSlots(
                locationId, normalizedVehicleType, startTime, endTime);
    }

    // Update Slot Status
    public ParkingSlot updateSlotStatus(Long slotId, String status) {

        String normalizedStatus = status == null ? null : status.trim().toUpperCase();

        if (normalizedStatus == null || !ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE, INACTIVE or MAINTENANCE");
        }

        ParkingSlot slot = getSlotById(slotId);
        slot.setStatus(normalizedStatus);

        return slotRepo.save(slot);
    }

    // Delete Slot
    public void deleteSlot(Long slotId) {

        ParkingSlot slot = getSlotById(slotId);

        // Keep slot history if bookings are associated with it.
        slot.setStatus("INACTIVE");
        slotRepo.save(slot);
    }
}
