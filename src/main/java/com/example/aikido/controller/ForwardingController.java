package com.example.aikido.controller;

import com.example.aikido.service.ForwardingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ForwardingController {

	private final ForwardingService forwardingService;

	public ForwardingController(ForwardingService forwardingService) {
		this.forwardingService = forwardingService;
	}

	@PostMapping("/api/{pathVariable}")
	public ResponseEntity<String> method(@PathVariable String pathVariable, @RequestBody Object requestBody) {
		return forwardingService.forward(pathVariable, requestBody);
	}
}