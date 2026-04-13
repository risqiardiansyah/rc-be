package com.test.rc.service;

import com.test.rc.dto.request.CreateProductRequest;
import com.test.rc.dto.response.ProductResponse;
import com.test.rc.entity.Product;
import com.test.rc.exception.ResourceNotFoundException;
import com.test.rc.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

	private final ProductRepository productRepository;

	@Transactional
	public ProductResponse createProduct(CreateProductRequest request) {
		Product product = Product.builder()
				.name(request.getName())
				.price(request.getPrice())
				.stock(request.getStock())
				.build();

		Product saved = productRepository.save(product);
		log.info("Produk dibuat: id={}, name={}, stock={}", saved.getId(), saved.getName(), saved.getStock());
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> getAllProducts() {
		return productRepository.findAll()
				.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public ProductResponse getProductById(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Produk dengan id " + id + " tidak ditemukan"));
		return toResponse(product);
	}

	private ProductResponse toResponse(Product p) {
		return ProductResponse.builder()
				.id(p.getId())
				.name(p.getName())
				.price(p.getPrice())
				.stock(p.getStock())
				.createdAt(p.getCreatedAt())
				.updatedAt(p.getUpdatedAt())
				.build();
	}
}