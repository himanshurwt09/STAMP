package com.stamp.ticketing.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stamp.ticketing.dto.ApiResponse;
import com.stamp.ticketing.dto.BookingRequest;
import com.stamp.ticketing.dto.BookingResponse;
import com.stamp.ticketing.entity.BookingStatus;
import com.stamp.ticketing.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {
	
	private final BookingService bookingService;
	
	@PostMapping
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<BookingResponse>> createBooking(@Valid @RequestBody BookingRequest request){
		BookingResponse booking=bookingService.createBooking(request);
		
		ApiResponse<BookingResponse> response=new ApiResponse<>(true,"boooking created sucessfully",booking);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
		
	}
	
	
	@DeleteMapping("/{bookingId}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Void>> cancleBooking(@PathVariable Long bookingId){
		bookingService.cancleBooking(bookingId);
		
		ApiResponse<Void> response=new ApiResponse<Void>(true, "Booking canclled successfully", null);
		
		return ResponseEntity.ok(response);
	}
	
	
	
	@GetMapping("/my-booking")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBooking(@RequestParam(defaultValue = "0")int page,
			                                          @RequestParam(defaultValue = "10")int size,
			                                          @RequestParam(required = false)BookingStatus status){
		Page<BookingResponse> bookings=bookingService.getMyBooking(page ,size,status);
		
		return ResponseEntity.ok(new ApiResponse<>(true,"Booking fetched successfully", bookings));
	}
	
	
	
	@GetMapping("/{bookingId}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable Long bookingId){
		BookingResponse booking=bookingService.getBookingById(bookingId);
		ApiResponse<BookingResponse> response=new ApiResponse<BookingResponse>(true,"Booking fetched successfully", booking);
		return ResponseEntity.ok(response);
	}

}
