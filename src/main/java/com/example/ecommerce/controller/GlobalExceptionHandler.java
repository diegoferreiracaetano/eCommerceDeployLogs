package com.example.ecommerce.controller;

import com.example.ecommerce.service.MetricLogger;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private final MetricLogger metrics;

	public GlobalExceptionHandler(MetricLogger metrics) {
		this.metrics = metrics;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException exception) {
		return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
	}

	@ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
	public ResponseEntity<Map<String, String>> validation(Exception exception) {
		return ResponseEntity.badRequest().body(Map.of("error", "Validation failed"));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> exception(Exception exception) {
		metrics.exception(exception);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Unexpected error"));
	}
}
