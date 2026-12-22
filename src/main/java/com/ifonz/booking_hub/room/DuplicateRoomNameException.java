package com.ifonz.booking_hub.room;

public class DuplicateRoomNameException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6137502718805778076L;

	public DuplicateRoomNameException(String name, Throwable t) {
		super("There is already a booked room for " + name, t);
	}

	public DuplicateRoomNameException(String name) {
		super("There is already a booked room for " + name);
	}

	
}
