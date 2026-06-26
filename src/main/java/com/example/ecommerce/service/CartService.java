package com.example.ecommerce.service;

import com.example.ecommerce.dto.CatalogDtos.CartItemResponse;
import com.example.ecommerce.dto.CatalogDtos.CartResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Item;
import com.example.ecommerce.model.OrderLine;
import com.example.ecommerce.model.User;
import com.example.ecommerce.model.UserOrder;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.ItemRepository;
import com.example.ecommerce.repository.UserOrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
	private final CartItemRepository cartItemRepository;
	private final ItemRepository itemRepository;
	private final UserOrderRepository userOrderRepository;
	private final MetricLogger metrics;

	public CartService(CartItemRepository cartItemRepository, ItemRepository itemRepository,
			UserOrderRepository userOrderRepository, MetricLogger metrics) {
		this.cartItemRepository = cartItemRepository;
		this.itemRepository = itemRepository;
		this.userOrderRepository = userOrderRepository;
		this.metrics = metrics;
	}

	@Transactional
	public CartResponse addToCart(User user, Long itemId, int quantity) {
		Item item = itemRepository.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Item not found"));
		CartItem cartItem = cartItemRepository.findByUserAndItem(user, item)
				.orElseGet(() -> new CartItem(user, item, 0));
		cartItem.addQuantity(quantity);
		cartItemRepository.save(cartItem);
		return getCart(user);
	}

	public CartResponse getCart(User user) {
		List<CartItemResponse> items = cartItemRepository.findByUser(user).stream()
				.map(this::toCartItem)
				.toList();
		BigDecimal total = items.stream()
				.map(CartItemResponse::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return new CartResponse(items, total);
	}

	@Transactional
	public UserOrder submitOrder(User user) {
		try {
			List<CartItem> cartItems = cartItemRepository.findByUser(user);
			if (cartItems.isEmpty()) {
				throw new IllegalArgumentException("Cart is empty");
			}
			List<OrderLine> lines = cartItems.stream()
					.map(cartItem -> new OrderLine(cartItem.getItem().getName(), cartItem.getItem().getPrice(), cartItem.getQuantity()))
					.toList();
			BigDecimal total = cartItems.stream()
					.map(cartItem -> cartItem.getItem().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			UserOrder order = userOrderRepository.save(new UserOrder(user, lines, total));
			cartItemRepository.deleteByUser(user);
			metrics.success("OrderRequest", user.getUsername());
			return order;
		} catch (RuntimeException exception) {
			metrics.failure("OrderRequest", user.getUsername(), exception.getMessage());
			throw exception;
		}
	}

	public List<UserOrder> history(User user) {
		return userOrderRepository.findByUserOrderByCreatedAtDesc(user);
	}

	private CartItemResponse toCartItem(CartItem cartItem) {
		BigDecimal lineTotal = cartItem.getItem().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
		return new CartItemResponse(
				cartItem.getItem().getId(),
				cartItem.getItem().getName(),
				cartItem.getItem().getPrice(),
				cartItem.getQuantity(),
				lineTotal);
	}
}
