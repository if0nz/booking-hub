package com.ifonz.booking_hub.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.ifonz.booking_hub.room.Room;

public class BookingTest {

	private final Booking booking = new Booking(mock(Room.class), "anna@example.com",
			Instant.parse("2027-01-12T10:00:00Z"), Instant.parse("2027-01-12T11:00:00Z"));
	
	@Test
	void cancelsAConfirmedBooking() {
		booking.cancel();
		
		assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
	}
	
	@Test
	void cannotBeCancelledTwice() {
		booking.cancel();
		
		assertThatThrownBy(booking::cancel).isInstanceOf(BookingAlreadyCancelledException.class);
	}
}
