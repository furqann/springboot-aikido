package com.example.aikido.controller;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
@AutoConfigureMockMvc
class ForwardingControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private MockRestServiceServer mockServer;

	@BeforeEach
	void setUp() {
		mockServer = MockRestServiceServer.bindTo(restTemplate).build();
	}

	@Test
	void methodAppendsPathVariableAndForwardsRequestBody() throws Exception {
		mockServer.expect(requestTo("https://httpbin.org/anything/widgets"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.content()
						.json("{\"name\":\"widget\"}"))
				.andRespond(withStatus(org.springframework.http.HttpStatus.ACCEPTED)
						.contentType(MediaType.APPLICATION_JSON)
						.body("{\"forwarded\":true}"));

		mockMvc.perform(post("/api/widgets")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"widget\"}"))
				.andExpect(status().isAccepted())
				.andExpect(content().json("{\"forwarded\":true}"));

		mockServer.verify();
	}

	@Test
	void rejectsUnapprovedRemoteBaseUrl() throws Exception {
		jdbcTemplate.update("UPDATE remote_endpoint SET base_url = ? WHERE id = 1", "http://127.0.0.1:8080/anything");
		try {
			mockMvc.perform(post("/api/widgets")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"widget\"}"))
				.andExpect(status().isBadGateway());
			mockServer.verify();
		} finally {
			jdbcTemplate.update("UPDATE remote_endpoint SET base_url = ? WHERE id = 1", "https://httpbin.org/anything");
		}
	}

	@Test
	void rejectsInvalidPathVariable() throws Exception {
		mockMvc.perform(post("/api/widgets!")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"widget\"}"))
			.andExpect(status().isBadRequest());

		mockServer.verify();
	}
}