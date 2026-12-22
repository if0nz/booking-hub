package com.ifonz.booking_hub.room;

public class DuplicateRoomNameException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6137502718805778076L;

	public DuplicateRoomNameException(String name, Throwable t) {
		super("A room named '" + name + "' already exists", t);
	}

	public DuplicateRoomNameException(String name) {
		super("A room named '" + name + "' already exists");
	}

	
}
