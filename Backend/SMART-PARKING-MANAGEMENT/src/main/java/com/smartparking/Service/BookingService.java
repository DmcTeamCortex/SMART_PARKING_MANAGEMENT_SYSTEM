package com.smartparking.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.Booking;
import com.smartparking.Entity.ParkingSlot;
import com.smartparking.Entity.User;
import com.smartparking.Entity.Vehicle;
import com.smartparking.Repository.BookingRepo;
import com.smartparking.Repository.ParkingSlotRepo;
import com.smartparking.Repository.UserRepo;
import com.smartparking.Repository.VehicleRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepo bookingRepo;
    private final UserRepo userRepo;
    private final VehicleRepo vehicleRepo;
    private final ParkingSlotRepo slotRepo;

    public Booking createBooking(
            Long userId,
            Long vehicleId,
            Long slotId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Invalid booking time range");
        }

        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Booking start time must be in the future");
        }

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Vehicle vehicle = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        ParkingSlot slot = slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!vehicle.getUser().getUserId().equals(userId)) {
            throw new IllegalArgumentException("Vehicle does not belong to this user");
        }

        if (vehicle.getVehicleType() == null || !vehicle.getVehicleType().equalsIgnoreCase(slot.getVehicleType())) {
            throw new IllegalArgumentException("Vehicle type does not match slot vehicle type");
        }

        if (!"ACTIVE".equals(slot.getStatus())) {
            throw new IllegalStateException("Slot is not active");
        }

        if (slot.getLocation() == null || !"ACTIVE".equals(slot.getLocation().getStatus())) {
            throw new IllegalStateException("Parking location is not active");
        }

        if (slotRepo.hasOverlappingBooking(slotId, startTime, endTime)) {
            throw new IllegalStateException("Slot is already booked for the selected time range");
        }

        long minutes = Duration.between(startTime, endTime).toMinutes();
        BigDecimal hourlyRate = slot.getLocation().getHourlyRate();
        BigDecimal amount = hourlyRate
                .multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        String bookingCode = generateUniqueBookingCode();

        Booking booking = new Booking();
        booking.setBookingCode(bookingCode);
        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setSlot(slot);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setTotalAmount(amount);
        booking.setStatus("PENDING_PAYMENT");

        return bookingRepo.save(booking);
    }

    private String generateUniqueBookingCode() {
        String code;
        do {
            code = "SPB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (bookingRepo.existsByBookingCode(code));
        return code;
    }

    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId) {
        return bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }

    @Transactional(readOnly = true)
    public Booking getBookingByCode(String bookingCode) {
        return bookingRepo.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }

    @Transactional(readOnly = true)
    public List<Booking> getUserBookings(Long userId) {
        return bookingRepo.findByUser_UserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    public Booking cancelBooking(Long bookingId) {
        Booking booking = getBookingById(bookingId);

        if (!"PENDING_PAYMENT".equals(booking.getStatus()) &&
                !"CONFIRMED".equals(booking.getStatus())) {
            throw new IllegalStateException("Booking cannot be cancelled in its current status");
        }

        booking.setStatus("CANCELLED");
        return bookingRepo.save(booking);
    }
}

