package com.example.ecommerce.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MetricLogger {
	private static final Logger LOGGER = LoggerFactory.getLogger("ecommerce.metrics");

	public void success(String event, String username) {
		LOGGER.info("metric={} outcome=success username={}", event, username);
	}

	public void failure(String event, String username, String reason) {
		LOGGER.warn("metric={} outcome=failure username={} reason={}", event, username, reason);
	}

	public void exception(Exception exception) {
		LOGGER.error("metric=Exception outcome=failure exception={} message={}",
				exception.getClass().getSimpleName(), exception.getMessage(), exception);
	}
}
