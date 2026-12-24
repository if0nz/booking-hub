package com.ifonz.booking_hub.booking;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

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
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "room_id")
	private Room room;
	
	private String bookedBy;
	private Instant startAt;
	private Instant endAt;
	
	@Enumerated(EnumType.STRING)
	private BookingStatus status;
	
	private Instant createdAt;
	
	protected Booking() {}

	public Booking(Room room, String bookedBy, Instant startAt, Instant endAt) {
		this.room = room;
		this.bookedBy = bookedBy;
		this.startAt = startAt;
		this.endAt = endAt;
		this.status = BookingStatus.CONFIRMED;
		this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

	public Long getId() {
		return id;
	}

	public Room getRoom() {
		return room;
	}

	public String getBookedBy() {
		return bookedBy;
	}

	public Instant getStartAt() {
		return startAt;
	}

	public Instant getEndAt() {
		return endAt;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
	
	/** Cancels this booking, freeing its time slot. */
	public void cancel() {
		if (this.status == BookingStatus.CANCELLED) {
			throw new BookingAlreadyCancelledException(id);
		}
		this.status = BookingStatus.CANCELLED;
	}
	
}