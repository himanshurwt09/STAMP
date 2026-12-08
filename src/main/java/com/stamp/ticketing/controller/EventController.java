package com.stamp.ticketing.controller;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stamp.ticketing.dto.ApiResponse;
import com.stamp.ticketing.dto.EventRequest;
import com.stamp.ticketing.entity.Event;
import com.stamp.ticketing.service.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {
	
	private final EventService eventService;
	
	//CREATE EVENT
	@PostMapping
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<ApiResponse<Event>> createEvent(@Valid @RequestBody EventRequest request ){
		Event event=eventService.createEvent(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,"Event created successfully", event));
	}
	
	@GetMapping
	@PreAuthorize("hasAnyRole('ORGANIZER','CUSTOMER')")
	public ResponseEntity<ApiResponse<Page<Event>>> getAllEvents(
			@RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(defaultValue = "id")String sortBy,
            @RequestParam(defaultValue = "asc")String direction,
            
            @RequestParam(defaultValue = "")String keyword,
            @RequestParam(required = false) String venue,
            
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate){
		
		return ResponseEntity.ok(new ApiResponse<>(true,"events fetched successfully",eventService.getAllEvents(page,size,sortBy,direction,keyword,venue,minPrice,maxPrice,startDate,endDate)));
		
	} 
	
	//GET EVENT BY ID
	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ORGANIZER','CUSTOMER')")
	public ResponseEntity<ApiResponse<Event>> getEventById(@PathVariable Long id){
		return ResponseEntity.ok(new ApiResponse<>(true,"Event fetched successfully",eventService.getEventById(id)));
	}
	
	//UPDATE EVENT
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<ApiResponse<Event>> updateEvent(@PathVariable Long id,@Valid @RequestBody EventRequest request){
		return ResponseEntity.ok(new ApiResponse<>(true,"Event update successfully", eventService.updateEvent(id, request))) ;
	}
	
	//DELETE EVENT
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable Long id){
		eventService.DeleteEvent(id);
		
		return ResponseEntity.ok(new ApiResponse<>(true,"Event deleted successfully", null));
	}
	

}
