package com.stamp.ticketing.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.stamp.ticketing.dto.EventRequest;
import com.stamp.ticketing.entity.Event;
import com.stamp.ticketing.entity.Role;
import com.stamp.ticketing.entity.User;
import com.stamp.ticketing.repository.EventRepository;
import com.stamp.ticketing.repository.UserRepository;

@Service
public class EventService {
	private final UserRepository userRepository;
	private final EventRepository eventRepository;
	
	public EventService(UserRepository userRepository, EventRepository eventRepository) {
		super();
		this.userRepository = userRepository;
		this.eventRepository = eventRepository;
	}

	
	

	//create event
	public Event createEvent(EventRequest request) {
		Event event=new Event();
		
		event.setTitle(request.getTitle());
		event.setDescription(request.getDescription());
		event.setVenue(request.getVenue());
		event.setEventDate(request.getEventDate());
		event.setPrice(request.getPrice());
		event.setTotalTickets(request.getTotalTickets());
		event.setAvaiableTickets(request.getTotalTickets());
		
		Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
		
		String email=authentication.getName();
		
		User organizer=userRepository.findByEmail(email).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Organizer not found"));
		
		if(organizer.getRole()!=Role.ORGANIZER) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only organizers can create events");
		}
		
		event.setOrganizer(organizer);
		
		return eventRepository.save(event);
	}
	
	//Get all events
	public Page<Event> getAllEvents(
			int page,
			int size,
			String sortby,
			String direction,
			String keyword,
			String venue,
			BigDecimal minPrice,
	        BigDecimal maxPrice,
	        LocalDateTime startDate,
	        LocalDateTime endDate){
		
		//validate pagination
		if (page < 0 || size <= 0 || size > 50) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters");
	    }
		
		//validate sorting fields
		if(!List.of("id","title","price","eventDate").contains(sortby)) {
			throw new  ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid sort field");
		}
		
		if(minPrice!=null && maxPrice!=null && minPrice.compareTo(maxPrice)>0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"minmum price cannot exceed maximum price");
		}
		if(startDate!=null && endDate!=null && startDate.isAfter(endDate)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Start date cannot be after end date");
			
		}
		Sort sort;
		
		if(direction.equalsIgnoreCase("desc")) {
			sort=Sort.by(sortby).descending();
		}else if(direction.equalsIgnoreCase("asc")) {
			sort=Sort.by(sortby).ascending();
		}else {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Direction must be asc or desc");
		}
		
		Pageable pageable=PageRequest.of(page, size,sort);
		
		return eventRepository.searchAndFilterEvents(keyword, venue, minPrice, maxPrice, startDate, endDate, pageable);
		
	}
	
	//GET EVENT BY ID 
	public Event getEventById(Long id) {
		return eventRepository.findById(id).orElseThrow(()->
		    new ResponseStatusException(HttpStatus.NOT_FOUND,
				"Event not found with ID:"+id
				)
		);
	}
	
	//UPDATE EVENT
	public Event updateEvent(Long id,EventRequest request) {
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
		
		String email=authentication.getName();
		
		User organizer=userRepository.findByEmail(email).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Organizer not found"));
		
		Event event=eventRepository.findByIdAndOrganizer_Id(id,organizer.getId()).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found with ID:"+id));
		
		event.setTitle(request.getTitle());
		event.setDescription(request.getDescription());
		event.setVenue(request.getVenue());
		event.setEventDate(request.getEventDate());
		event.setPrice(request.getPrice());
		event.setTotalTickets(request.getTotalTickets());
		
		return eventRepository.save(event);
	}
	
	//DELETE EVENT
	public void DeleteEvent(Long id) {
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
		
		String email=authentication.getName();
		
		User organizer=userRepository.findByEmail(email).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Organizer not found"));
		
		Event event=eventRepository.findByIdAndOrganizer_Id(id,organizer.getId()).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found with ID:"+id));
		
		eventRepository.delete(event);
		
	}

}
