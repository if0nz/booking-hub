package com.ifonz.booking_hub.booking;

import java.time.Instant;

public record BookingResponse(Long id, Long roomId, String bookedBy, Instant startAt, Instant endAt, BookingStatus status,
		Instant createdAt) {

	static BookingResponse from(Booking booking) {
		return new BookingResponse(booking.getId(), booking.getRoom().getId(), booking.getBookedBy(), booking.getStartAt(),
				booking.getEndAt(), booking.getStatus(), booking.getCreatedAt());
		
	}
}
