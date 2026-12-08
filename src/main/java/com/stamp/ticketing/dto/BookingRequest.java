package com.stamp.ticketing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequest {
	@NotNull(message = "Event id is required")
	@Positive(message = "Event id must be greater than zero")
	private Long eventId;
	
	@NotNull(message = "Ticket quantity is requried")
	@Positive(message = "Quantity must be greater than zero")
	private Integer quantity;

}
