package com.example.aikido.config;

import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ForwardingUrlConfiguration {

	@Bean
	Set<String> allowedBaseUrls() {
		return Set.of("https://httpbin.org/anything");
	}
}