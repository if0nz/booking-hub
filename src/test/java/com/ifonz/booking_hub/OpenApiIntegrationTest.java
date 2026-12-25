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
public class OpenApiIntegrationTest {

	private static final String CANCEL = "$.paths['/api/bookings/{id}/cancel'].post";
	
	@Autowired
	MockMvc mvc;
	
	@Test
	void documentsTheCancellationResponses() throws Exception {
		mvc.perform(get("/v3/api-docs"))
		.andExpect(status().isOk())
		.andExpect(jsonPath(CANCEL + ".responses['200']").exists())
		.andExpect(jsonPath(CANCEL + ".responses['404']").exists())
		.andExpect(jsonPath(CANCEL + ".responses['409']").exists());
	}
}
