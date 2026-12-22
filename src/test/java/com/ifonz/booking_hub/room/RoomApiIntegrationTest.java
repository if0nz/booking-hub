package com.ifonz.booking_hub.room;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ifonz.booking_hub.TestcontainersConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class RoomApiIntegrationTest {

	@Autowired
	MockMvc mvc;
	
	@Test
	void createsARoomThenRejectsTheSameName() throws Exception {
		String body = """
				{"name":"Cassiopea", "capacity": 6}
				""";
		mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(body))
		.andExpect(status().isCreated())
		.andExpect(jsonPath("$.id").isNumber());
		
		mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(body))
		.andExpect(status().isConflict());
	}
}
