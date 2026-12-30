package com.example.aikido.service;

import com.example.aikido.repository.RemoteUrlRepository;
import java.net.URI;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class ForwardingService {

	private final RemoteUrlRepository remoteUrlRepository;
	private final RestTemplate restTemplate;

	public ForwardingService(RemoteUrlRepository remoteUrlRepository, RestTemplate restTemplate) {
		this.remoteUrlRepository = remoteUrlRepository;
		this.restTemplate = restTemplate;
	}

	public ResponseEntity<String> forward(String pathVariable, Object requestBody) {
		URI targetUri = UriComponentsBuilder.fromUriString(remoteUrlRepository.findBaseUrl())
				.pathSegment(pathVariable)
				.build()
				.encode()
				.toUri();
		return restTemplate.exchange(targetUri, HttpMethod.POST, new HttpEntity<>(requestBody), String.class);
	}
}