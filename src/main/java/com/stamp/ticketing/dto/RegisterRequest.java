package com.stamp.ticketing.dto;

import com.stamp.ticketing.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
	@NotBlank(message = "Name cannot be empty") 
	String name,
	
	@Email(message = "please provide a valid email")
	@NotBlank(message="Email cant be empty") 
	String email,
	
	@NotBlank(message ="password cannot be empty" )
	@Size(min = 8,max=64,message = "password must be at least 8 characters")
	String password,
	
	@NotNull(message = "role is requried(COSTOMER or ORGANIZER)")
	Role role) {
	
	

}
