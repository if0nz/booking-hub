package com.ifonz.booking_hub.booking;

public class BookingConflictException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1011699288080783291L;

	public BookingConflictException(Long roomId) {
		super("Room number "+roomId+" has a conflicting booking.");
	}
	
	public BookingConflictException(Long roomId, Throwable cause) {
		super("Room number "+roomId+" has a conflicting booking.", cause);
	}
	
}
