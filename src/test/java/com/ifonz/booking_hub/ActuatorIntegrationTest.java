package com.ifonz.booking_hub;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class ActuatorIntegrationTest {

	@Autowired
	MockMvc mvc;
	
	@Test
	void reportsTheApplicationAsHealthy() throws Exception {
		mvc.perform(get("/actuator/health"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.status").value("UP"));
	}
	
	@Test
	void doesNotExposeTheEnvironment() throws Exception {
		mvc.perform(get("/actuator/env"))
		.andExpect(status().isNotFound());
	}
}
