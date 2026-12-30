package com.aya.jobtrackr.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class ApplicationApiTest  {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsAnApplication() throws Exception {
		String json = "{\"companyName\":\"Acme\",\"roleTitle\":\"Intern\",\"status\":\"APPLIED\"}";

		mockMvc.perform(post("/api/applications")
				        .contentType(MediaType.APPLICATION_JSON)
				        .content(json))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.companyName").value("Acme"));
	}

	@Test
	void returns404WhenApplicationDoesNotExist() throws Exception {
		mockMvc.perform(get("/api/applications/999999"))
				.andExpect(status().isNotFound());
	}

}
