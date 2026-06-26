package com.example.ecommerce.controller;

import com.example.ecommerce.dto.AuthDtos.CreateUserRequest;
import com.example.ecommerce.dto.AuthDtos.LoginRequest;
import com.example.ecommerce.dto.AuthDtos.UserResponse;
import com.example.ecommerce.security.JwtService;
import com.example.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.util.Map;

@RestController
public class AuthController {
	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService) {
		this.userService = userService;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@PostMapping("/api/user/create")
	public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
		var user = userService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(user.getId(), user.getUsername()));
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.username(), request.password()));
			String token = jwtService.createToken(request.username());
			return ResponseEntity.ok()
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
					.body(Map.of("token", token, "tokenType", "Bearer"));
		} catch (AuthenticationException exception) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
		}
	}

	@GetMapping("/api/user/me")
	public UserResponse me(Principal principal) {
		var user = userService.findByUsername(principal.getName());
		return new UserResponse(user.getId(), user.getUsername());
	}
}
