package com.example.aikido.service;

import com.example.aikido.repository.RemoteUrlRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ForwardingService {

	private final RemoteUrlRepository remoteUrlRepository;
	private final RestTemplate restTemplate;

	public ForwardingService(RemoteUrlRepository remoteUrlRepository, RestTemplate restTemplate) {
		this.remoteUrlRepository = remoteUrlRepository;
		this.restTemplate = restTemplate;
	}

	public ResponseEntity<String> forward(String pathVariable, Object requestBody) {
		String targetUrl = remoteUrlRepository.findBaseUrl() + "/" + pathVariable;
		return restTemplate.exchange(targetUrl, HttpMethod.POST, new HttpEntity<>(requestBody), String.class);
	}
}