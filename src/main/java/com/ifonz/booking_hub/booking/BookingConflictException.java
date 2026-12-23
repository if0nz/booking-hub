package com.ifonz.booking_hub.booking;

public class BookingConflictException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1011699288080783291L;

	public BookingConflictException(Long id) {
		super("Room number "+id+" has a conflicting booking.");
	}
	
}
