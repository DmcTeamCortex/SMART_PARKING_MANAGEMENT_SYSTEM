package com.smartparking.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.Booking;
import com.smartparking.Entity.Payment;
import com.smartparking.Repository.BookingRepo;
import com.smartparking.Repository.ParkingSlotRepo;
import com.smartparking.Repository.PaymentRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {
	private final PaymentRepo paymentRepo;
	private final BookingRepo bookingRepo;
	private final ParkingSlotRepo slotRepo;
	
	public Payment createPayment(Long bookingId,String paymentMethod) {
		Booking booking=bookingRepo.findById(bookingId)
				.orElseThrow(() -> new IllegalArgumentException("Booking not found"));
		
		if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
            throw new IllegalStateException("Booking is not awaiting payment");
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method is required");
        }
        Payment payment=new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(paymentMethod.trim().toUpperCase());
        payment.setPaymentStatus("INITIATED");
        
        return paymentRepo.save(payment);
	}
	@Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId) {
        return paymentRepo.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByBooking(Long bookingId) {
        return paymentRepo.findByBooking_BookingId(bookingId);
    }
    public Payment updatePaymentStatus(
    		Long paymentId,
    		String status,
    		String transactionId) {
    	String normalizedStatus=status==null?null:status.trim().toUpperCase();
    	if(!List.of("SUCCESS","FAILED").contains(normalizedStatus)) {
    		throw new IllegalArgumentException("Invalid payment status: must be SUCCESS or FAILED");
    	}
    	Payment payment=getPaymentById(paymentId);
    	if(!"INITATED".equals(payment.getPaymentStatus())) {
    		throw new IllegalStateException("Payment has already been processed");
    	}
    	String normalizedTxnId=(transactionId==null || transactionId.isBlank())
    			?null:transactionId.trim();
    	if ("SUCCESS".equals(normalizedStatus) && normalizedTxnId == null) {
            throw new IllegalArgumentException("Transaction ID is required for SUCCESS payment");
        }

        if (normalizedTxnId != null && paymentRepo.existsByTransactionId(normalizedTxnId)) {
            throw new IllegalArgumentException("Transaction ID already exists");
        }
        Booking booking=payment.getBooking();
        if ("SUCCESS".equals(normalizedStatus)) {
            if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
                throw new IllegalStateException("Booking is no longer eligible for payment confirmation");
            }
            if (slotRepo.hasOverlappingBooking(
                    booking.getSlot().getSlotId(),
                    booking.getStartTime(),
                    booking.getEndTime())) {
                throw new IllegalStateException("Slot has an overlapping confirmed or active booking");
            }
            booking.setStatus("CONFIRMED");
            bookingRepo.save(booking);
    }
        payment.setPaymentStatus(normalizedStatus);
        payment.setTransactionId(normalizedTxnId);
        payment.setPaymentDate(LocalDateTime.now());
        
        return paymentRepo.save(payment);
    } 
}
