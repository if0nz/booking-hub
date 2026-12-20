package com.ifonz.booking_hub.booking;

import java.time.Instant;

import com.ifonz.booking_hub.room.Room;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "room_id")
	private Room room;
	
	private String bookedBy;
	private Instant startAt;
	private Instant endAt;
	
	@Enumerated(EnumType.STRING)
	private BookingStatus status;
	
	private Instant createdAt;
	
	protected Booking() {}

	public Booking(Long id, Room room, String bookedBy, Instant startAt, Instant endAt, BookingStatus status) {
		super();
		this.id = id;
		this.room = room;
		this.bookedBy = bookedBy;
		this.startAt = startAt;
		this.endAt = endAt;
		this.status = status;
		this.createdAt = Instant.now();
	}
	
}