package com.stamp.ticketing.repository;

import java.util.Optional;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.stamp.ticketing.entity.Booking;
import com.stamp.ticketing.entity.BookingStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long>{
	
	Page<Booking> findByUser_Id(Long userId,Pageable pageable);
	
	Page<Booking> findByUser_IdAndStatus(Long userId,BookingStatus status,Pageable pageable);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT b FROM Booking b WHERE b.id= :bookingId AND b.user.email= :email")
	Optional<Booking> findBookingForCancellation(@Param("bookingId") Long bookingId,
			                                     @Param("email") String email);
	
	
	Optional<Booking> findByIdAndUser_Email(Long bookingId,String email);
	
	
}
