package com.smartparking.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.Entity.Booking;
import com.smartparking.Service.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

	  private final BookingService bookingService;

	    @PostMapping
	    public ResponseEntity<ApiResponse<Booking>> createBooking(
	            @RequestParam Long userId,
	            @RequestParam Long vehicleId,
	            @RequestParam Long slotId,
	            @RequestParam LocalDateTime startTime,
	            @RequestParam LocalDateTime endTime) {

	        Booking booking = bookingService.createBooking(
	                userId, vehicleId, slotId, startTime, endTime);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(booking));
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<Booking>> getBookingById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(bookingService.getBookingById(id)));
	    }

	    @GetMapping("/code/{bookingCode}")
	    public ResponseEntity<ApiResponse<Booking>> getBookingByCode(
	            @PathVariable String bookingCode) {

	        return ResponseEntity.ok(
	                ApiResponse.success(bookingService.getBookingByCode(bookingCode)));
	    }

	    @GetMapping("/user/{userId}")
	    public ResponseEntity<ApiResponse<List<Booking>>> getUserBookings(
	            @PathVariable Long userId) {

	        return ResponseEntity.ok(
	                ApiResponse.success(bookingService.getUserBookings(userId)));
	    }

	    @GetMapping
	    public ResponseEntity<ApiResponse<List<Booking>>> getAllBookings() {

	        return ResponseEntity.ok(
	                ApiResponse.success(bookingService.getAllBookings()));
	    }

	    @PatchMapping("/{id}/cancel")
	    public ResponseEntity<ApiResponse<String>> cancelBooking(
	            @PathVariable Long id) {

	        bookingService.cancelBooking(id);

	        return ResponseEntity.ok(
	                ApiResponse.success("Booking cancelled successfully"));
	    }
}
