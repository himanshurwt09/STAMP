package com.stamp.ticketing.dto;

import com.stamp.ticketing.entity.Role;

public record AuthResponse(
		String token,
		String name,
		String email,
		Role role
		) {

	

}
