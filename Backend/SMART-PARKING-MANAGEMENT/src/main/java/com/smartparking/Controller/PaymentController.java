package com.smartparking.Controller;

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
import com.smartparking.Entity.Payment;
import com.smartparking.Service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

	  private final PaymentService paymentService;

	    @PostMapping
	    public ResponseEntity<ApiResponse<Payment>> createPayment(
	            @RequestParam Long bookingId,
	            @RequestParam String paymentMethod) {

	        Payment payment = paymentService.createPayment(bookingId, paymentMethod);

	        return ResponseEntity.status(HttpStatus.CREATED)
	                .body(ApiResponse.success(payment));
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<ApiResponse<Payment>> getPaymentById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                ApiResponse.success(paymentService.getPaymentById(id)));
	    }

	    @GetMapping("/booking/{bookingId}")
	    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentsByBooking(
	            @PathVariable Long bookingId) {

	        return ResponseEntity.ok(
	                ApiResponse.success(paymentService.getPaymentsByBooking(bookingId)));
	    }

	    @PatchMapping("/{id}/status")
	    public ResponseEntity<ApiResponse<Payment>> updatePaymentStatus(
	            @PathVariable Long id,
	            @RequestParam String status,
	            @RequestParam(required = false) String transactionId) {

	        Payment updatedPayment = paymentService.updatePaymentStatus(
	                id, status, transactionId);

	        return ResponseEntity.ok(ApiResponse.success(updatedPayment));
	    }
}
