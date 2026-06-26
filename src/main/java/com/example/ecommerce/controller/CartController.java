package com.example.ecommerce.controller;

import com.example.ecommerce.dto.AuthDtos.AddToCartRequest;
import com.example.ecommerce.dto.CatalogDtos.CartResponse;
import com.example.ecommerce.dto.CatalogDtos.OrderLineResponse;
import com.example.ecommerce.dto.CatalogDtos.OrderResponse;
import com.example.ecommerce.model.UserOrder;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.service.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CartController {
	private final CartService cartService;
	private final UserService userService;

	public CartController(CartService cartService, UserService userService) {
		this.cartService = cartService;
		this.userService = userService;
	}

	@PostMapping("/api/cart/addToCart")
	public CartResponse addToCart(@Valid @RequestBody AddToCartRequest request, Principal principal) {
		return cartService.addToCart(userService.findByUsername(principal.getName()), request.itemId(), request.quantity());
	}

	@GetMapping("/api/cart")
	public CartResponse cart(Principal principal) {
		return cartService.getCart(userService.findByUsername(principal.getName()));
	}

	@PostMapping("/api/order/submit")
	public OrderResponse submitOrder(Principal principal) {
		return toOrderResponse(cartService.submitOrder(userService.findByUsername(principal.getName())));
	}

	@GetMapping("/api/order/history")
	public List<OrderResponse> history(Principal principal) {
		return cartService.history(userService.findByUsername(principal.getName())).stream()
				.map(this::toOrderResponse)
				.toList();
	}

	private OrderResponse toOrderResponse(UserOrder order) {
		return new OrderResponse(
				order.getId(),
				order.getCreatedAt(),
				order.getTotal(),
				order.getLines().stream()
						.map(line -> new OrderLineResponse(line.getItemName(), line.getUnitPrice(), line.getQuantity()))
						.toList());
	}
}
