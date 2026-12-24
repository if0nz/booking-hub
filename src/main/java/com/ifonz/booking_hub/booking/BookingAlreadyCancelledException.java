package com.ifonz.booking_hub.booking;

public class BookingAlreadyCancelledException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7508801277447561561L;

	public BookingAlreadyCancelledException(Long bookingId) {
		super("Booking %s is already cancelled".formatted(bookingId));
	}
}
