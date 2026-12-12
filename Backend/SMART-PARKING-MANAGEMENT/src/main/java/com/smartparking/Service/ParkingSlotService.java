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
	private static final List<String> ALLOWED_STATUSES=List.of("ACTIVE","INACTIVE","MAINTENANCE");
	private final ParkingSlotRepo slotRepo;
	private final ParkingLocationRepo locationRepo;
	private final UserRepo userRepo;
	
	public ParkingSlot addSlot(Long locationId,Long adminId,ParkingSlot slot) {
		ParkingLocation location=locationRepo.findById(locationId)
				.orElseThrow(()->new IllegalArgumentException("Location not found"));
		
		User admin=userRepo.findById(adminId)
				.orElseThrow(() -> new IllegalArgumentException("Admin not found"));
		
		if(!"ADMIN".equals(admin.getRole())) {
			throw new IllegalArgumentException("Only ADMIN users can add parking slots");
		}
		String normalizedSlotNumber = slot.getSlotNumber().trim().toUpperCase();
        if (slotRepo.findByLocation_LocationIdAndSlotNumber(locationId, normalizedSlotNumber).isPresent()) {
            throw new IllegalArgumentException("Slot number already exists at this location");
        }
        String normalizedVehicle=slot.getVehicleType()==null
        		? null:slot.getVehicleType().trim().toUpperCase();
        slot.setSlotNumber(normalizedSlotNumber);
        slot.setVehicleType(normalizedVehicle);
        slot.setLocation(location);
        slot.setCreatedBy(admin);
        slot.setStatus("ACTIVE");
        
        return slotRepo.save(slot);
	}
	@Transactional(readOnly = true)
    public ParkingSlot getSlotById(Long slotId) {
        return slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
    }

    @Transactional(readOnly = true)
    public List<ParkingSlot> getSlotsByLocation(Long locationId) {
        return slotRepo.findByLocation_LocationId(locationId);
    }
    @Transactional(readOnly=true)
    public List<ParkingSlot> getAvailableSlots(
    		Long locationId,
    		String vehicleType,
    		LocalDateTime startTime,
    		LocalDateTime endTime){
    	
    	if(startTime==null ||endTime==null || !startTime.isBefore(endTime)) {
    		throw new IllegalArgumentException("Invalid booking time range");
    	}
    	String normalizedVehicleType=(vehicleType==null ||vehicleType.isBlank())
    			? null:vehicleType.trim().toUpperCase();
    	return slotRepo.findAvailableSlots(locationId, normalizedVehicleType, startTime, endTime);
    }
    public ParkingSlot updateSlotStatus(Long slotId,String status) {
    	String normalizedStatus = status == null ? null : status.trim().toUpperCase();
        if (normalizedStatus == null || !ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid slot status");
        }
        ParkingSlot slot=getSlotById(slotId);
        slot.setStatus(normalizedStatus);
        
        return slotRepo.save(slot);
    }
    public void deleteSlot(Long slotId) {
    	ParkingSlot slot=getSlotById(slotId);
    	slotRepo.delete(slot);
    }
}
