package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomNotFoundException;
import com.ifonz.booking_hub.room.RoomRepository;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
	
	static final Instant START = Instant.parse("2027-01-12T10:00:00Z");
	static final Instant END = Instant.parse("2027-01-12T11:00:00Z");
	static final CreateBookingRequest REQUEST = new CreateBookingRequest(1L, "anna@example.com", START, END);
	
	@Mock
	BookingRepository bookings;
	
	@Mock
	RoomRepository rooms;
	
	@InjectMocks
	BookingService service;
	
	@Test
	void saveABookingForAFreeSlot() {
		given(rooms.findById(1L)).willReturn(Optional.of(new Room("Orion", 8)));
		given(bookings.existsOverlapping(1L, BookingStatus.CONFIRMED, START, END)).willReturn(false);
		given(bookings.save(any(Booking.class))).willAnswer(invocation -> invocation.getArgument(0));
		
		BookingResponse response = service.create(REQUEST);
		
		assertThat(response.bookedBy()).isEqualTo("anna@example.com");
        assertThat(response.status()).isEqualTo(BookingStatus.CONFIRMED);
	}
	
	@Test
	void rejectsAnOverlappingBooking() {
		given(rooms.findById(1L)).willReturn(Optional.of(new Room("Orion", 8)));
		given(bookings.existsOverlapping(1L, BookingStatus.CONFIRMED, START, END))
        .willReturn(true);
		
		assertThatThrownBy(() -> service.create(REQUEST)).isInstanceOf(BookingConflictException.class);
		then(bookings).should(never()).save(any());
	}
	
	@Test
	void rejectsAnUnkownRoom() {
		given(rooms.findById(1L)).willReturn(Optional.empty());
		assertThatThrownBy(() -> service.create(REQUEST)).isInstanceOf(RoomNotFoundException.class);
	}
	
	@Test
	void translatesADatabaseOverlapIntoAConflict() {
		given(rooms.findById(1L)).willReturn(Optional.of(new Room("Orion", 8)));
		given(bookings.existsOverlapping(1L, BookingStatus.CONFIRMED, START, END)).willReturn(false);
		given(bookings.save(any(Booking.class))).willThrow(new DataIntegrityViolationException("overlap"));
		
		assertThatThrownBy(() -> service.create(REQUEST)).isInstanceOf(BookingConflictException.class);
	}
}
