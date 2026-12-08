package com.stamp.ticketing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventRequest {
	
	@NotBlank(message="Event title is requried")
	@Size(max = 150)
	private String title;
	
	@Size(max = 100)
	private String description;
	
	@NotBlank(message = "Venue is requried")
	@Size(max=100)
	private String venue;
	
	@NotNull(message = "Event date is requried")
	private LocalDateTime eventDate;
	
	@NotNull(message = "price is requried")
	@DecimalMin(value = "0.0",message = "Price cannot be negative")
	private BigDecimal price;
	
	@NotNull(message = "Total tickets are requried ")
	@Positive(message = "total tickets must be greater than zero")
	private Integer totalTickets;

}
