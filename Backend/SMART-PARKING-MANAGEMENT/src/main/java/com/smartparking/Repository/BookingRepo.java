package com.smartparking.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.Booking;

@Repository
public interface BookingRepo extends JpaRepository<Booking,Long> {
	
	Optional<Booking>findByBookingCode(String bookingCode);
	
	List<Booking>findByUser_UserId(Long userId);
	
	List<Booking>findBySlot_SlotId(Long slotId);
	
	List<Booking>findByStatus(String status);
	
	List<Booking>findByUser_UserIdAndStatus(Long userId,String status);
	
	//List<Booking> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
	
	boolean existsByBookingCode(String bookingCode);
	
	List<Booking> findByUser_UserIdOrderByCreatedAtDesc(Long userId);

}
