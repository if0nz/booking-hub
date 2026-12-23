package com.ifonz.booking_hub.booking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.nio.file.Paths;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.ifonz.booking_hub.TestcontainersConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class BookingApiIntegrationTest {

	@Autowired
	MockMvc mvc;
	
	private final String BODY_BOOKING_BASE = """
			{"roomId": %d, "bookedBy": "anna@example.com", "startAt": "%s", "endAt": "%s"}
			""";
	
	@Test
	void createsARoomThenRejectsTheSameName() throws Exception {
		long roomId = getRoomId();
		
		send(roomId, "2027-01-12T10:00:00Z", "2027-01-12T11:00:00Z")
		.andExpect(status().isCreated());
		
		send(roomId, "2027-01-12T10:30:00Z", "2027-01-12T11:30:00Z")
		.andExpect(status().isConflict());
		
		send(roomId, "2027-01-12T11:00:00Z", "2027-01-12T12:00:00Z")
		.andExpect(status().isCreated());
	}

	private long getRoomId() throws Exception {
		String bodyRoom = """
				{"name":"Andromeda", "capacity": 6}
				""";
		var path = Paths.get(new URI(mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(bodyRoom))
		.andReturn().getResponse().getHeader("Location")).getPath());
		return Long.parseLong(path.getName(path.getNameCount() - 1).toString());
	}
	
	private ResultActions send(long roomId, String startAt, String endAt) throws Exception {
		return mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
				.content(BODY_BOOKING_BASE.
						formatted(roomId, Instant.parse(startAt), Instant.parse(endAt))));
	}
}
