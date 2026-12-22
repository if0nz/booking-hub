package com.ifonz.booking_hub.room;

import java.time.Instant;

public record RoomResponse(Long id, String name, int capacity, Instant createdAt) {

}
