package com.smartparking.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.smartparking.DTO.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	 @ExceptionHandler(IllegalArgumentException.class)
	    public ResponseEntity<ApiResponse<Void>> handleBadRequest(
	            IllegalArgumentException ex) {

	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(ApiResponse.error(ex.getMessage()));
	    }

	    // Handles invalid operations or conflicts
	    @ExceptionHandler(IllegalStateException.class)
	    public ResponseEntity<ApiResponse<Void>> handleConflict(
	            IllegalStateException ex) {

	        return ResponseEntity
	                .status(HttpStatus.CONFLICT)
	                .body(ApiResponse.error(ex.getMessage()));
	    }

	    // Handles unexpected errors
	    @ExceptionHandler(Exception.class)
	    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
	            Exception ex) {

	        return ResponseEntity
	                .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(ApiResponse.error("Something went wrong. Please try again later."));
	    }
}
