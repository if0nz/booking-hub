package com.ifonz.booking_hub.room;

public class RoomNotFoundException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -360200115839165947L;

	public RoomNotFoundException(Long roomId) {
		super("Room %d not found".formatted(roomId));
	}
}
