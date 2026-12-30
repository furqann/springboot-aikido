package com.example.aikido.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RemoteUrlRepository {

	private final JdbcTemplate jdbcTemplate;

	public RemoteUrlRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public String findBaseUrl() {
		return jdbcTemplate.queryForObject("SELECT base_url FROM remote_endpoint WHERE id = 1", String.class);
	}
}