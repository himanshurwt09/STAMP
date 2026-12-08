package com.stamp.ticketing.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest (
		@NotBlank @Email String email,
		@NotBlank String password) {
	
}



//in morden java dto should be defined as "record" which automatically
//creates getters seters const,equals,hashcode behind the senes in a single line