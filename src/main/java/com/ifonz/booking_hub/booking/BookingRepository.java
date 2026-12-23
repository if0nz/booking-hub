package com.ifonz.booking_hub.booking;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long>{

	@Query("select count(b) > 0 from Booking b where b.room.id = :roomId and b.status = :status and b.startAt < :endAt and b.endAt > :startAt")
	boolean existsOverlapping(@Param("roomId") Long roomId, @Param("status") BookingStatus status, 
			@Param("startAt") Instant startAt, @Param("endAt") Instant endAt);

}
