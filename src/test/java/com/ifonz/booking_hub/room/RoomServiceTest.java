package com.ifonz.booking_hub.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

	@Mock
	RoomRepository rooms;
	
	@InjectMocks
	RoomService service;
	
	@Test
	void savesAsNewRoom() {
		given(rooms.saveAndFlush(any())).willAnswer(invocation -> invocation.getArgument(0));
		
		RoomResponse response = service.create(new CreateRoomRequest("Aurora", 8));
		
		assertThat(response.name()).isEqualTo("Aurora");
        assertThat(response.capacity()).isEqualTo(8);
        assertThat(response.createdAt()).isNotNull();
	}
	
    @Test
    void reportsADuplicateName() {
        given(rooms.saveAndFlush(any(Room.class)))
            .willThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> service.create(new CreateRoomRequest("Aurora", 8)))
            .isInstanceOf(DuplicateRoomNameException.class);
    }
    
    @Test
    void listsRoomsSortedByName() {
    	given(rooms.findAll(Sort.by("name")))
    		.willReturn(List.of(new Room("Aurora",8), new Room("Borealis", 4)));
    	
    	List<RoomResponse> result = service.findAll();
    	
    	assertThat(result).extracting(RoomResponse::name).containsExactly("Aurora", "Borealis");
    }
    
}
