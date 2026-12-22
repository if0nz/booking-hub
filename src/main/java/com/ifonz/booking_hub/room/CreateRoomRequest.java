package com.ifonz.booking_hub.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateRoomRequest(@NotBlank String name, @Positive int capacity) {
	
}
