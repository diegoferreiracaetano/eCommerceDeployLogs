package com.example.ecommerce.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
	@GetMapping("/")
	public Map<String, Object> home() {
		return Map.of(
				"application", "eCommerce Application",
				"status", "UP",
				"publicEndpoints", new String[] {"/api/items", "/api/user/create", "/login"},
				"protectedEndpoints", new String[] {"/api/user/me", "/api/cart", "/api/order/history"});
	}
}
