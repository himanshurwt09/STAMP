package com.stamp.ticketing.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.stamp.ticketing.entity.Event;

import jakarta.persistence.LockModeType;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>{

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT e from Event e WHERE e.id = :eventId")
	Optional<Event> findWithLockingById(@Param("eventId") Long eventId);

	Optional<Event> findByIdAndOrganizer_Id(Long id, Long organizerId);
	
@Query("""
    SELECT e FROM Event e
    WHERE
    (
        COALESCE(:keyword, '') = ''
        OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    AND
    (
        COALESCE(:venue, '') = ''
        OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))
    )
    AND e.price >= COALESCE(:minPrice, e.price)
    AND e.price <= COALESCE(:maxPrice, e.price)
    AND e.eventDate >= COALESCE(:startDate, e.eventDate)
    AND e.eventDate <= COALESCE(:endDate, e.eventDate)
    """)
Page<Event> searchAndFilterEvents(
    @Param("keyword") String keyword,
    @Param("venue") String venue,
    @Param("minPrice") BigDecimal minPrice,
    @Param("maxPrice") BigDecimal maxPrice,
    @Param("startDate") LocalDateTime startDate,
    @Param("endDate") LocalDateTime endDate,
    Pageable pageable
);

}
