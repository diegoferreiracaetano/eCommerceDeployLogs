package com.example.ecommerce.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;

@Entity
public class CartItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User user;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	private Item item;

	@Min(1)
	private int quantity;

	protected CartItem() {
	}

	public CartItem(User user, Item item, int quantity) {
		this.user = user;
		this.item = item;
		this.quantity = quantity;
	}

	public Long getId() {
		return id;
	}

	public Item getItem() {
		return item;
	}

	public int getQuantity() {
		return quantity;
	}

	public void addQuantity(int amount) {
		this.quantity += amount;
	}
}
