package com.ifonz.booking_hub.booking;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.ifonz.booking_hub.room.RoomNotFoundException;

@WebMvcTest(BookingController.class)
public class BookingControllerTest {

	@Autowired
	MockMvc mvc;
	
	@MockitoBean
	BookingService service;
	
	static final String VALID = """
			{"roomId": 99, "bookedBy": "anna@example.com", "startAt": "2027-01-12T10:00:00Z", "endAt": "2027-01-12T11:00:00Z"}
			""";
	
	private ResultActions send(String body) throws Exception {
		return mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body));
	}
	
	@Test
	void createsABooking() throws Exception {
		Instant start = Instant.parse("2027-01-12T10:00:00Z");
		given(service.create(any())).willReturn(
				new BookingResponse(
						42L, 99L, "anna@example.com", start, start.plusSeconds(3600), BookingStatus.CONFIRMED, start)
				);
		send(VALID).andExpect(status().isCreated())
		.andExpect(header().string("Location", endsWith("/api/bookings/42")))
		.andExpect(jsonPath("$.status").value("CONFIRMED"));
	}
	
	@Test
	void rejectsMissingFields() throws Exception {
		send("{}")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.roomId").exists())
        .andExpect(jsonPath("$.errors.bookedBy").exists())
        .andExpect(jsonPath("$.errors.startAt").exists())
        .andExpect(jsonPath("$.errors.endAt").exists());
		then(service).shouldHaveNoInteractions();
	}
	
	@Test
    void rejectsAnEndBeforeTheStart() throws Exception {
        send(VALID.replace("T11:00:00Z", "T09:00:00Z"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.endAfterStart").exists());
        then(service).shouldHaveNoInteractions();
    }
	
    @Test
    void reportsAnUnknownRoom() throws Exception {
        given(service.create(any())).willThrow(new RoomNotFoundException(99L));

        send(VALID)
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail").value("Room 99 not found"));
    }
    
    @Test
    void reportsAConflict() throws Exception {
        given(service.create(any())).willThrow(new BookingConflictException(99L));

        send(VALID)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.detail").exists());
    }
}
