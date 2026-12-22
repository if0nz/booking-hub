package com.ifonz.booking_hub.room;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.BDDMockito.given;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RoomController.class)
public class RoomControllerTest {

	@Autowired
	MockMvc mvc;

	@MockitoBean
	RoomService roomService;

	@Test
	void createsARoomAndReturnsItsLocation() throws Exception {
		BDDMockito.given(roomService.create(new CreateRoomRequest("Aurora", 8)))
		.willReturn(new RoomResponse(42L, "Aurora", 8,
                Instant.parse("2027-01-12T09:00:00Z")));
		
		mvc.perform(post("/api/rooms")
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"name":"Aurora","capacity":8}
					"""))
		.andExpect(status().isCreated())
		.andExpect(header().string("Location", endsWith("/api/rooms/42")))
	    .andExpect(jsonPath("$.id").value(42))
	    .andExpect(jsonPath("$.name").value("Aurora"))
	    .andExpect(jsonPath("$.capacity").value(8));
	}
	
	@Test
	void rejectsAnInvalidRoom() throws Exception {
	    mvc.perform(post("/api/rooms")
	            .contentType(MediaType.APPLICATION_JSON)
	            .content("""
	                {"name": " ", "capacity": 0}
	                """))
	        .andExpect(status().isBadRequest())
	        ;

	    BDDMockito.then(roomService).shouldHaveNoInteractions();
	}
	
	@Test
	void rejectsADuplicateName() throws Exception {
		given(roomService.create(new CreateRoomRequest("Aurora", 8)))
		.willThrow(new DuplicateRoomNameException("Aurora"));
		
		mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON)
		.content("""
				{"name":"Aurora","capacity":8}
				"""))
		.andExpect(status().isConflict())
		.andExpect(jsonPath("$.detail").exists());
	}
}
