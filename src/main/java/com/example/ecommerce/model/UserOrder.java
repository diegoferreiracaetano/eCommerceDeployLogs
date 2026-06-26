package com.example.ecommerce.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
public class UserOrder {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User user;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = jakarta.persistence.FetchType.EAGER)
	private List<OrderLine> lines = new ArrayList<>();

	private BigDecimal total;
	private Instant createdAt;

	protected UserOrder() {
	}

	public UserOrder(User user, List<OrderLine> lines, BigDecimal total) {
		this.user = user;
		this.total = total;
		this.createdAt = Instant.now();
		lines.forEach(line -> line.attachTo(this));
		this.lines.addAll(lines);
	}

	public Long getId() {
		return id;
	}

	public List<OrderLine> getLines() {
		return lines;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
