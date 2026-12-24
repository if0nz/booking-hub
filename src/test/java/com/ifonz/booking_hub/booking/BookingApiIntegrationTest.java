package com.ifonz.booking_hub.booking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@CleanDatabase
@Import(TestcontainersConfiguration.class)
public class BookingApiIntegrationTest {

	@Autowired
	MockMvc mvc;
	
	private final String bodyBookingBase = """
			{"roomId": %d, "bookedBy": "anna@example.com", "startAt": "%s", "endAt": "%s"}
			""";
	
	@Test
	void rejectsOverlappingButAcceptsAdjacentBookings() throws Exception {
		long roomId = getRoomId();
		
		send(roomId, "2027-01-12T10:00:00Z", "2027-01-12T11:00:00Z")
		.andExpect(status().isCreated());
		
		send(roomId, "2027-01-12T10:30:00Z", "2027-01-12T11:30:00Z")
		.andExpect(status().isConflict());
		
		send(roomId, "2027-01-12T11:00:00Z", "2027-01-12T12:00:00Z")
		.andExpect(status().isCreated());
	}
	
	@Test
	void cancellingABookingFreesItsSlot() throws Exception {
		long bookingId = createBookingId(getRoomId());
		
		mvc.perform(post("/api/bookings/{id}/cancel", bookingId))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.status").value("CANCELLED"));
	}

	@Test
	void cannotCancelTheSameBookingTwice() throws Exception {
		long bookingId = createBookingId(getRoomId());
		
		mvc.perform(post("/api/bookings/{id}/cancel", bookingId))
		.andExpect(status().isOk());
		
		mvc.perform(post("/api/bookings/{id}/cancel", bookingId))
		.andExpect(status().isConflict())
		.andExpect(jsonPath("$.detail").value("Booking %d is already cancelled".formatted(bookingId)));
	}
	
	void returnsNotFoundForAnUnknownBooking() throws Exception {
		mvc.perform(post("/api/bookings/{id}/cancel", 999999))
		.andExpect(status().isNotFound());
	}
	
	private long getRoomId() throws Exception {
		String bodyRoom = """
				{"name":"Andromeda", "capacity": 6}
				""";
		
		String location = mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(bodyRoom))
		.andExpect(status().isCreated())
		.andReturn().getResponse().getHeader("Location");
		return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
	}
	
	private ResultActions send(long roomId, String startAt, String endAt) throws Exception {
		return mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
				.content(bodyBookingBase.
						formatted(roomId, Instant.parse(startAt), Instant.parse(endAt))));
	}
	
	private long createBookingId(long roomId) throws Exception {
		String location = send(roomId, "2027-01-12T10:00:00Z", "2027-01-12T11:00:00Z")
		.andExpect(status().isCreated())
		.andReturn().getResponse().getHeader("Location");
		return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
	}
}
