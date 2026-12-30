package com.example.aikido.service;

import com.example.aikido.repository.RemoteUrlRepository;
import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class ForwardingService {

	private static final Pattern VALID_PATH_VARIABLE = Pattern.compile("[A-Za-z0-9_-]{1,128}");

	private final RemoteUrlRepository remoteUrlRepository;
	private final RestTemplate restTemplate;
	private final Set<String> allowedBaseUrls;

	public ForwardingService(RemoteUrlRepository remoteUrlRepository, RestTemplate restTemplate,
			@Value("${forwarding.allowed-base-urls}") List<String> allowedBaseUrls) {
		this.remoteUrlRepository = remoteUrlRepository;
		this.restTemplate = restTemplate;
		this.allowedBaseUrls = Set.copyOf(allowedBaseUrls);
	}

	public ResponseEntity<String> forward(String pathVariable, Object requestBody) {
		if (pathVariable == null || !VALID_PATH_VARIABLE.matcher(pathVariable).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid path variable");
		}

		URI baseUri = validateBaseUrl(remoteUrlRepository.findBaseUrl());
		URI targetUri = UriComponentsBuilder.fromUri(baseUri)
				.pathSegment(pathVariable)
				.build()
				.encode()
				.toUri();
		return restTemplate.exchange(targetUri, HttpMethod.POST, new HttpEntity<>(requestBody), String.class);
	}

	private URI validateBaseUrl(String baseUrl) {
		if (baseUrl == null || !allowedBaseUrls.contains(baseUrl)) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Configured forwarding URL is not allowed");
		}

		URI baseUri;
		try {
			baseUri = URI.create(baseUrl);
		} catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Configured forwarding URL is invalid", exception);
		}

		String scheme = baseUri.getScheme();
		if (!baseUri.isAbsolute() || baseUri.isOpaque() || baseUri.getHost() == null
				|| baseUri.getUserInfo() != null || baseUri.getQuery() != null || baseUri.getFragment() != null
				|| !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
				|| baseUri.getPort() == 0 || baseUri.getPort() > 65535) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Configured forwarding URL is invalid");
		}

		return baseUri;
	}
}