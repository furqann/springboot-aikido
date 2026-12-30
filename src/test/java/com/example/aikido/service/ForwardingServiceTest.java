package com.example.aikido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.aikido.repository.RemoteUrlRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class ForwardingServiceTest {

	@Test
	void allowsHttpWhenExactBaseUrlIsAllowlisted() {
		String baseUrl = "http://legacy.example/forward";
		RemoteUrlRepository repository = new RemoteUrlRepository(new JdbcTemplate()) {
			@Override
			public String findBaseUrl() {
				return baseUrl;
			}
		};

		RestTemplate restTemplate = new RestTemplate();
		MockRestServiceServer mockServer = MockRestServiceServer.bindTo(restTemplate).build();
		mockServer.expect(requestTo(baseUrl + "/widgets"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

		ForwardingService service = new ForwardingService(repository, restTemplate, List.of(baseUrl));

		assertEquals(HttpStatus.OK, service.forward("widgets", Map.of("name", "widget")).getStatusCode());
		mockServer.verify();
	}
}