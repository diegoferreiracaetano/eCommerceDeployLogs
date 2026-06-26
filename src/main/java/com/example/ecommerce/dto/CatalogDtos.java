package com.example.ecommerce.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class CatalogDtos {
	private CatalogDtos() {
	}

	public record ItemResponse(Long id, String name, BigDecimal price) {
	}

	public record CartItemResponse(Long itemId, String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
	}

	public record CartResponse(List<CartItemResponse> items, BigDecimal total) {
	}

	public record OrderLineResponse(String itemName, BigDecimal unitPrice, int quantity) {
	}

	public record OrderResponse(Long id, Instant createdAt, BigDecimal total, List<OrderLineResponse> lines) {
	}
}
