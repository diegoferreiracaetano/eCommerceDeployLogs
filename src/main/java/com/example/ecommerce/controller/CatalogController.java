package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CatalogDtos.ItemResponse;
import com.example.ecommerce.repository.ItemRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class CatalogController {
	private final ItemRepository itemRepository;

	public CatalogController(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	@GetMapping
	public List<ItemResponse> list() {
		return itemRepository.findAll().stream()
				.map(item -> new ItemResponse(item.getId(), item.getName(), item.getPrice()))
				.toList();
	}
}
