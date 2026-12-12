package com.smartparking.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.ParkingSlot;

@Repository
public interface ParkingSlotRepo extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findByLocation_LocationId(Long locationId);

    List<ParkingSlot> findByLocation_LocationIdAndStatus(Long locationId, String status);

    Optional<ParkingSlot> findByLocation_LocationIdAndSlotNumber(Long locationId, String slotNumber);

    @Query("""
        SELECT s FROM ParkingSlot s
        WHERE s.location.locationId = :locationId
          AND s.status = 'ACTIVE'
          AND (:vehicleType IS NULL OR s.vehicleType = :vehicleType)
          AND NOT EXISTS (
              SELECT b.bookingId FROM Booking b
              WHERE b.slot.slotId = s.slotId
                AND b.status IN ('CONFIRMED', 'ACTIVE')
                AND b.startTime < :endTime
                AND b.endTime > :startTime
          )
        """)
    List<ParkingSlot> findAvailableSlots(
            @Param("locationId") Long locationId,
            @Param("vehicleType") String vehicleType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.slot.slotId = :slotId
          AND b.status IN ('CONFIRMED', 'ACTIVE')
          AND b.startTime < :endTime
          AND b.endTime > :startTime
        """)
    boolean hasOverlappingBooking(
            @Param("slotId") Long slotId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}