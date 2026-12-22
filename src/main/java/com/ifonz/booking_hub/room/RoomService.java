package com.ifonz.booking_hub.room;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class RoomService {

	private final RoomRepository repository;

	public RoomService(RoomRepository repository) {
		this.repository = repository;
	}

	public RoomResponse create(CreateRoomRequest createRoomRequest) {
		try {
			Room room = repository.saveAndFlush(new Room(createRoomRequest.name(), createRoomRequest.capacity()));
			return new RoomResponse(room.getId(), room.getName(), room.getCapacity(),
					room.getCreatedAt());
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateRoomNameException(createRoomRequest.name(), e);
		}
	}

}
