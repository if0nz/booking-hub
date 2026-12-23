package com.ifonz.booking_hub.booking;

import java.time.Instant;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(@NotNull Long roomId, @NotNull String bookedBy, @NotNull Instant startAt, @NotNull Instant endAt) {

	@AssertTrue(message = "endAt must be after startAt")
	public boolean isEndAfterStart() {
		return startAt == null || endAt == null || endAt.isAfter(startAt);
	}
	
}
