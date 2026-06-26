package com.example.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class AuthDtos {
	private AuthDtos() {
	}

	public record CreateUserRequest(
			@NotBlank String username,
			@NotBlank String password,
			@NotBlank String confirmPassword) {
	}

	public record LoginRequest(@NotBlank String username, @NotBlank String password) {
	}

	public record UserResponse(Long id, String username) {
	}

	public record AddToCartRequest(@NotNull Long itemId, @Min(1) int quantity) {
	}
}
