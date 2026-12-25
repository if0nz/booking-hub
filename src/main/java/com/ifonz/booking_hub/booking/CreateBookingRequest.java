package com.ifonz.booking_hub.booking;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest(@NotNull Long roomId, @NotNull String bookedBy, @NotNull Instant startAt, @NotNull Instant endAt) {

	@Schema(hidden = true)
	@AssertTrue(message = "endAt must be after startAt")
	public boolean isEndAfterStart() {
		return startAt == null || endAt == null || endAt.isAfter(startAt);
	}
	
}
