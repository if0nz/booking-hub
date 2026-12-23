package com.ifonz.booking_hub.booking;

import java.time.Instant;

public record CreateBookingRequest(Long roomId, String bookedBy, Instant startAt, Instant endAt) {

}
