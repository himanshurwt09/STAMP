package com.stamp.ticketing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Table(name = "events")
public class Event {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false,length = 150)
	private String title;
	
	@Column(length = 1000)
	private String description;
	
	@Column(nullable = false)
	private String venue;
	
	@Column(nullable = false,precision = 10,scale = 2)
	private BigDecimal price;
	
	@Column(nullable = false)
	private LocalDateTime eventDate;
	
	@Column(nullable = false)
	private Integer totalTickets;
	
	@Column(nullable = false,name = "availble_tickets")
	private Integer avaiableTickets;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "organizer_id",nullable = false)
	private User organizer;
	
	
	
	
	

}
