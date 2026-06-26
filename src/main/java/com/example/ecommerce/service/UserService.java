package com.example.ecommerce.service;

import com.example.ecommerce.dto.AuthDtos.CreateUserRequest;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final MetricLogger metrics;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, MetricLogger metrics) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.metrics = metrics;
	}

	@Transactional
	public User create(CreateUserRequest request) {
		try {
			validateCreateRequest(request);
			User user = userRepository.save(new User(request.username(), passwordEncoder.encode(request.password())));
			metrics.success("CreateUser", user.getUsername());
			return user;
		} catch (RuntimeException exception) {
			metrics.failure("CreateUser", request.username(), exception.getMessage());
			throw exception;
		}
	}

	public User findByUsername(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Authenticated user does not exist"));
	}

	private void validateCreateRequest(CreateUserRequest request) {
		if (request.password().length() < 8) {
			throw new IllegalArgumentException("Password must be at least 8 characters");
		}
		if (!request.password().equals(request.confirmPassword())) {
			throw new IllegalArgumentException("Password confirmation does not match");
		}
		if (userRepository.existsByUsername(request.username())) {
			throw new IllegalArgumentException("Username already exists");
		}
	}
}
