package com.test.rc.controller;

import com.test.rc.dto.request.CancelOrderRequest;
import com.test.rc.dto.request.CreateOrderRequest;
import com.test.rc.dto.response.ApiResponse;
import com.test.rc.dto.response.OrderResponse;
import com.test.rc.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	/**
	 * POST /api/orders
	 * Buat pesanan baru — endpoint utama dengan perlindungan race condition
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
			@Valid @RequestBody CreateOrderRequest request) {
		OrderResponse response = orderService.createOrder(request);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(ApiResponse.success("Pesanan berhasil dibuat", response));
	}

	/**
	 * GET /api/orders
	 * Ambil semua order
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
		List<OrderResponse> orders = orderService.getAllOrders();
		return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data order", orders));
	}

	/**
	 * GET /api/orders/{id}
	 * Ambil order berdasarkan ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
		OrderResponse order = orderService.getOrderById(id);
		return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data order", order));
	}

	/**
	 * GET /api/orders/customer/{customerName}
	 * Ambil semua order milik customer tertentu
	 */
	@GetMapping("/customer/{customerName}")
	public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByCustomer(
			@PathVariable String customerName) {
		List<OrderResponse> orders = orderService.getOrdersByCustomer(customerName);
		return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data order customer", orders));
	}
	
	@PostMapping("/cancel")
	public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@RequestBody CancelOrderRequest request) {
		OrderResponse order = orderService.cancelOrder(request.getOrderId());
		
		return ResponseEntity.ok(ApiResponse.success("Order Berhasil dicancel", order));
	}
}
