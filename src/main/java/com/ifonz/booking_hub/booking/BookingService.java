package com.ifonz.booking_hub.booking;

import java.time.Instant;
import java.util.Optional;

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
			return BookingResponse.from(bookings.save(new Booking(room.get(), request.bookedBy(), startAt, endAt)));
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
		return BookingResponse.from(booking);
	}

}