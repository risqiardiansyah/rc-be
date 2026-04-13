package com.test.rc.config;

import com.test.rc.entity.Product;
import com.test.rc.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

	/**
	 * Seed data hanya berjalan di profile "dev" dan "default".
	 * Di production dan test, seed ini tidak berjalan.
	 */
	@Bean
	@Profile({"dev", "default"})
	public CommandLineRunner seedData(ProductRepository productRepository) {
		return args -> {
			if (productRepository.count() > 0) {
				log.info("Data sudah ada, skip seeding.");
				return;
			}

			List<Product> products = List.of(
					Product.builder()
							.name("Laptop Gaming ASUS ROG")
							.price(new BigDecimal("25000000"))
							.stock(5)
							.build(),
					Product.builder()
							.name("iPhone 15 Pro Max")
							.price(new BigDecimal("22000000"))
							.stock(3)
							.build(),
					Product.builder()
							.name("Headphone Sony WH-1000XM5")
							.price(new BigDecimal("4500000"))
							.stock(1)     // ← stok 1, ideal untuk test race condition
							.build(),
					Product.builder()
							.name("Mechanical Keyboard Keychron K2")
							.price(new BigDecimal("1200000"))
							.stock(10)
							.build()
			);

			productRepository.saveAll(products);
			log.info("Seed data berhasil: {} produk ditambahkan.", products.size());
		};
	}
}
