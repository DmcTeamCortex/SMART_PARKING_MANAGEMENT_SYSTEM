package com.smartparking.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ApiResponse<T> {

	 private String status;
	    private T data;
	    private String message;

	    public static <T> ApiResponse<T> success(T data) {
	        return new ApiResponse<>("success", data, null);
	    }

	    public static <T> ApiResponse<T> error(String message) {
	        return new ApiResponse<>("error", null, message);
	    }
}
