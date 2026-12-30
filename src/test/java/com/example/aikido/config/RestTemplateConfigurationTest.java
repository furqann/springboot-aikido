package com.example.aikido.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestTemplate;

class RestTemplateConfigurationTest {

	@Test
	void doesNotFollowRedirects() throws IOException {
		AtomicBoolean redirectTargetCalled = new AtomicBoolean();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/redirect", exchange -> {
			exchange.getRequestBody().readAllBytes();
			exchange.getResponseHeaders().add("Location", "/destination");
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		server.createContext("/destination", exchange -> {
			redirectTargetCalled.set(true);
			exchange.sendResponseHeaders(200, -1);
			exchange.close();
		});
		server.start();

		try {
			RestTemplate restTemplate = new RestTemplateConfiguration().restTemplate(new RestTemplateBuilder());
			String targetUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/redirect";

			assertEquals(HttpStatus.FOUND,
					restTemplate.postForEntity(targetUrl, "request", String.class).getStatusCode());
			assertFalse(redirectTargetCalled.get());
		} finally {
			server.stop(0);
		}
	}
}