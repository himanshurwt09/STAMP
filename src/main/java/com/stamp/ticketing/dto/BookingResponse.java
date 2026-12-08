package com.stamp.ticketing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.stamp.ticketing.entity.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
	
    private Long id;
	private String eventTitle;
	private Integer quantity;
	private BigDecimal totalPrice;
	private BookingStatus status;
	private LocalDateTime bookedAt;
	
	
	
}
