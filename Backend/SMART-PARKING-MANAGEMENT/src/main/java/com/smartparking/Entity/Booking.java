package com.smartparking.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "booking_id")
	    private Long bookingId;

	    @Column(name = "booking_code", length = 50, nullable = false, unique = true)
	    private String bookingCode;

	    @ManyToOne
	    @JoinColumn(name = "user_id", insertable = false, updatable = false)
	    private User user;

	    @ManyToOne
	    @JoinColumns({
	        @JoinColumn(name = "user_id", referencedColumnName = "user_id"),
	        @JoinColumn(name = "vehicle_id", referencedColumnName = "vehicle_id")
	    })
	    private Vehicle vehicle;

	    @ManyToOne
	    @JoinColumn(name = "slot_id", nullable = false)
	    private ParkingSlot slot;

	    @Column(name = "start_time", nullable = false)
	    private LocalDateTime startTime;

	    @Column(name = "end_time", nullable = false)
	    private LocalDateTime endTime;

	    @Column(name = "total_amount", precision = 10, scale = 2, nullable = false)
	    private BigDecimal totalAmount;

	    @Column(name = "status", length = 30)
	    private String status = "PENDING_PAYMENT";

	    @Column(name = "created_at", insertable = false, updatable = false)
	    private LocalDateTime createdAt;
}
