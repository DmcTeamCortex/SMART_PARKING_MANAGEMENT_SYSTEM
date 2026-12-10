package com.smartparking.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "payment_id")
	    private Long paymentId;

	    @ManyToOne
	    @JoinColumn(name = "booking_id", nullable = false)
	    private Booking booking;

	    @Column(name = "transaction_id", length = 100, unique = true)
	    private String transactionId;

	    @Column(name = "amount", precision = 10, scale = 2, nullable = false)
	    private BigDecimal amount;

	    @Column(name = "payment_method", length = 30)
	    private String paymentMethod;

	    @Column(name = "payment_status", length = 30)
	    private String paymentStatus = "INITIATED";

	    @Column(name = "payment_date")
	    private LocalDateTime paymentDate;
}
