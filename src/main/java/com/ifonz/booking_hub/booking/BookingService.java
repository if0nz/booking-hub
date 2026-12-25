package com.ifonz.booking_hub.booking;

import java.time.Instant;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomNotFoundException;
import com.ifonz.booking_hub.room.RoomRepository;

@Service
public class BookingService {

	private final BookingRepository bookings;
	private final RoomRepository rooms;
	
	private static final Logger log = LoggerFactory.getLogger(BookingService.class);
	
	public BookingService(BookingRepository bookings, RoomRepository rooms) {
		this.bookings = bookings;
		this.rooms = rooms;
	}
	
	public BookingResponse create(CreateBookingRequest request) {
		Long roomId = request.roomId();
		Optional<Room> room = rooms.findById(roomId);
		if (room.isEmpty()) {
			throw new RoomNotFoundException(roomId);
		}
		Instant startAt = request.startAt();
		Instant endAt = request.endAt();
		if (bookings.existsOverlapping(roomId, BookingStatus.CONFIRMED, startAt, endAt)) {
			throw new BookingConflictException(roomId);
		}
		try {
			Booking saved = bookings.save(new Booking(room.get(), request.bookedBy(), startAt, endAt));
			log.info("Booking {} created for room {}", saved.getId(), roomId);
			return BookingResponse.from(saved);
		} catch (DataIntegrityViolationException dive) {
			throw new BookingConflictException(roomId, dive);
		}
	}

	@Transactional
	public BookingResponse cancel(long id) {
		Optional<Booking> found = bookings.findById(id);
		if (found.isEmpty()) {
			throw new BookingNotFoundException(id);
		}
		Booking booking = found.get();
		booking.cancel();
		log.info("Booking {} cancelled", id);
		return BookingResponse.from(booking);
	}

}