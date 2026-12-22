package com.ifonz.booking_hub.room;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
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
			return RoomResponse.from(room);
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateRoomNameException(createRoomRequest.name(), e);
		}
	}

	public List<RoomResponse> findAll() {
		return repository.findAll(Sort.by("name")).stream()
				.map(r -> RoomResponse.from(r)).toList();
	}

}
