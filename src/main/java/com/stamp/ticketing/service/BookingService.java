package com.stamp.ticketing.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.stamp.ticketing.dto.BookingRequest;
import com.stamp.ticketing.dto.BookingResponse;
import com.stamp.ticketing.entity.Booking;
import com.stamp.ticketing.entity.BookingStatus;
import com.stamp.ticketing.entity.Event;
import com.stamp.ticketing.entity.User;
import com.stamp.ticketing.repository.BookingRepository;
import com.stamp.ticketing.repository.EventRepository;
import com.stamp.ticketing.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {
	private final BookingRepository bookingRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	
	
	private BookingResponse convertToResponse(Booking booking) {
	    return new BookingResponse(
	        booking.getId(),
	        booking.getEvent().getTitle(),
	        booking.getQuantity(),
	        booking.getTotalPrice(),
	        booking.getStatus(),
	        booking.getBookedAt()
	    );
	}
	
	@Transactional
	public BookingResponse createBooking(BookingRequest request) {
		
		//1.get authenticated user
		Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
		
		if(authentication==null||!authentication.isAuthenticated()
				||authentication.getPrincipal().equals("anonymousUser")) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please longin first");
		}
		
		String email=authentication.getName();
		
		
		User user=userRepository.findByEmail(email).orElseThrow(()->
		          new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
		
		//2.Find Event
		Event event=eventRepository.findWithLockingById(request.getEventId()).orElseThrow(()->
		  new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));
		
		if(request.getQuantity()==null||request.getQuantity()<0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be at least 1");
		}
		
		
		//3.Check event date
		if(event.getEventDate().isBefore(LocalDateTime.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Event has Already passed");
		}
		
		//4.check available tickets
		if(event.getAvaiableTickets()<request.getQuantity()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Not enough tickets avaiable");
		}
		
		//5.Calculate total price
		BigDecimal totalPrice=event.getPrice().multiply(
				BigDecimal.valueOf(request.getQuantity()
						)
				);
		
		//6.create booking
		Booking booking=new Booking();
		
		booking.setUser(user);
		booking.setEvent(event);
		booking.setQuantity(request.getQuantity());
		booking.setTotalPrice(totalPrice);
		booking.setStatus(BookingStatus.CONFIRMED);
		booking.setBookedAt(LocalDateTime.now());
	
		//7.reduce available tickets
		event.setAvaiableTickets(
				event.getAvaiableTickets()-request.getQuantity());
		
		eventRepository.save(event);
		
		Booking savedBooking=bookingRepository.save(booking);
		return convertToResponse(savedBooking);
		
	}
	
	
	
	@Transactional
	public void cancleBooking(Long bookingId) {
		//1: get authenticated user
		Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
		if(authentication== null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")){
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please Login first");
		}
		
		String email=authentication.getName();
		
		//2.find booking belonging to this user
		
		Booking booking=bookingRepository.findBookingForCancellation(bookingId, email).orElseThrow(
				()->new ResponseStatusException(HttpStatus.NOT_FOUND,"booking not found")
				);
		
		//3.prevent double cancellation
		if(booking.getStatus()==BookingStatus.CANCELLED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,"Booking is already cancelled");
		}
		
		//4.Lock the event row
		Event event=eventRepository.findWithLockingById(booking.getEvent().getId()).orElseThrow(
				()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found")
		);
		
		//5. restore available  tickets
		int restoredTickets=event.getAvaiableTickets()+booking.getQuantity();
		
		if(restoredTickets>event.getTotalTickets()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,"Tickets inventory inconsistency detected");
		}
		
		event.setAvaiableTickets(restoredTickets);
		
		//6. update booking status
		booking.setStatus(BookingStatus.CANCELLED);
		
		eventRepository.save(event);
		bookingRepository.save(booking);
	}
	
	@Transactional
	public Page<BookingResponse> getMyBooking(int page,int size,BookingStatus status){
		
		if(page<0 || size<=0 || size>50 ) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalis pagination parameters");
		}
		//1.get auth user
		
		Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
		if(authentication== null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")){
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please Login first");
		}
		
		String email=authentication.getName();
		
		//2. find user in db
		
		User user=userRepository.findByEmail(email).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
		
		Pageable pageable=PageRequest.of(page, size,Sort.by("bookedAt").descending());
		
		//4..find all booking  to the user
		
		if(status==null) {
			return bookingRepository.findByUser_Id(user.getId(),pageable).map(this::convertToResponse);
		}
		return bookingRepository.findByUser_IdAndStatus(user.getId(), status, pageable).map(this::convertToResponse);
		
	}
	
	@Transactional
	public BookingResponse getBookingById(Long bookingId) {
		
		Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
		if(authentication== null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")){
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please Login first");
		}
		
		String email=authentication.getName();
		
		Booking booking= bookingRepository.findByIdAndUser_Email(bookingId, email).orElseThrow(()->
		new ResponseStatusException(HttpStatus.NOT_FOUND,"Booking not found"));
		
		return convertToResponse(booking);
	}

}
