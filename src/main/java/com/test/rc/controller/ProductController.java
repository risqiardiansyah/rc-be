package com.test.rc.controller;

import com.test.rc.dto.request.CreateProductRequest;
import com.test.rc.dto.response.ApiResponse;
import com.test.rc.dto.response.ProductResponse;
import com.test.rc.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	/**
	 * POST /api/products
	 * Tambah produk baru
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
			@Valid @RequestBody CreateProductRequest request) {
		ProductResponse response = productService.createProduct(request);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(ApiResponse.success("Produk berhasil dibuat", response));
	}

	/**
	 * GET /api/products
	 * Ambil semua produk
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
		List<ProductResponse> products = productService.getAllProducts();
		return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data produk", products));
	}

	/**
	 * GET /api/products/{id}
	 * Ambil produk berdasarkan ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
		ProductResponse product = productService.getProductById(id);
		return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data produk", product));
	}
}
