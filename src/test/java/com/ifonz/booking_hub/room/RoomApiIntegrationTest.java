package com.ifonz.booking_hub.room;

import static org.hamcrest.Matchers.containsInRelativeOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import com.ifonz.booking_hub.CleanDatabase;
import com.ifonz.booking_hub.TestcontainersConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@CleanDatabase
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
	
	@Test
	void listsRoomsOrderedByName() throws Exception {
		for (String name : new String[] {"Delta", "Sigma"}) {
			String body = """
					{"name":"%s", "capacity": 4}
					""".formatted(name);
			mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isCreated());
		}
		
		mvc.perform(get("/api/rooms"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$[*].name", containsInRelativeOrder("Delta", "Sigma")));
	}
}
