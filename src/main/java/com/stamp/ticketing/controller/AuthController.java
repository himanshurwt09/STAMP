package com.stamp.ticketing.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stamp.ticketing.dto.ApiResponse;
import com.stamp.ticketing.dto.AuthResponse;
import com.stamp.ticketing.dto.LoginRequest;
import com.stamp.ticketing.dto.RegisterRequest;
import com.stamp.ticketing.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {
	
	private final AuthService authService;

	public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}
	
	@PostMapping("/register")
	public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request){
		AuthResponse response=authService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Registration successfully",response));
	}
	
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request){
		AuthResponse response=authService.login(request);
		return ResponseEntity.ok(new ApiResponse<>(true,"Login successfully",response));
	}

}
