package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.ifonz.booking_hub.room.Room;
import com.ifonz.booking_hub.room.RoomRepository;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class BookingServiceCancelTest {

	@Mock
	BookingRepository bookings;
	
	@Mock
	RoomRepository rooms;
	
	@InjectMocks
	BookingService service;
	
	@Test
	void cancelsAnExistingBooking() {
		Booking booking = new Booking(mock(Room.class), "anna@example.com",
				Instant.parse("2027-01-12T10:00:00Z"), Instant.parse("2027-01-12T11:00:00Z"));
		ReflectionTestUtils.setField(booking, "id", 7L);
		
		when(bookings.findById(7L)).thenReturn(Optional.of(booking));
		
		service.cancel(7L);
		
		assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
	}
	
	@Test
	void failsWhenTheBookingDoesNotExist() {
		when(bookings.findById(99L)).thenReturn(Optional.empty());
		
		assertThatThrownBy(() -> service.cancel(99L)).isInstanceOf(BookingNotFoundException.class);
	}
	
	@Test
	void logsTheCancellation(CapturedOutput output) {
		Booking booking = new Booking(mock(Room.class), "anna@example.com",
				Instant.parse("2027-01-12T10:00:00Z"), Instant.parse("2027-01-12T11:00:00Z"));
		ReflectionTestUtils.setField(booking, "id", 7L);
		when(bookings.findById(7L)).thenReturn(Optional.of(booking));
		service.cancel(7L);
		
		assertThat(output).contains("Booking 7 cancelled");
	}
}
