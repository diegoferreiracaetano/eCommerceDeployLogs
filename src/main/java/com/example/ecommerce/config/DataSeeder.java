package com.example.ecommerce.config;

import com.example.ecommerce.model.Item;
import com.example.ecommerce.repository.ItemRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
	@Bean
	CommandLineRunner seedItems(ItemRepository itemRepository) {
		return args -> {
			if (itemRepository.count() == 0) {
				itemRepository.save(new Item("Laptop", new BigDecimal("999.99")));
				itemRepository.save(new Item("Headphones", new BigDecimal("79.99")));
				itemRepository.save(new Item("Coffee Mug", new BigDecimal("12.50")));
			}
		};
	}
}
