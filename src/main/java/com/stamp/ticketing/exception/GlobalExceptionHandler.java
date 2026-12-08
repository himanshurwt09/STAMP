package com.stamp.ticketing.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.stamp.ticketing.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
	        MethodArgumentNotValidException ex) {

	    Map<String, String> errors = new HashMap<>();

	    ex.getBindingResult().getFieldErrors().forEach(error ->
	        errors.put(error.getField(), error.getDefaultMessage())
	    );

	    ApiResponse<Map<String, String>> response =
	            new ApiResponse<>(false, "Validation failed", errors);

	    return ResponseEntity.badRequest().body(response);
	}

	    
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiResponse<Void>> handleResponseStatusException(
	        ResponseStatusException ex) {

	    ApiResponse<Void> response =
	            new ApiResponse<>(false, ex.getReason(), null);

	    return ResponseEntity.status(ex.getStatusCode()).body(response);
	}
	
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
	        ResourceNotFoundException ex) {

	    ApiResponse<Void> response =
	            new ApiResponse<>(false, ex.getMessage(), null);

	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}
}

