package com.ifonz.booking_hub.booking;

public class BookingNotFoundException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3366586440391459125L;

	public BookingNotFoundException(Long bookingId) {
		super("Booking %s not found".formatted(bookingId));
	}
}
