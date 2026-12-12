package com.smartparking.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.Payment;

@Repository
public interface PaymentRepo extends JpaRepository<Payment,Long> {
	
	List<Payment> findByBooking_BookingId(Long bookingId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByPaymentStatus(String paymentStatus);

    boolean existsByTransactionId(String transactionId);
    
    //Optional<Payment> findTopByBooking_BookingIdOrderByPaymentDateDesc(Long bookingId);
}
