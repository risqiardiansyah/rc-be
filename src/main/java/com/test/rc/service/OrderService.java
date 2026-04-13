package com.test.rc.service;

import com.test.rc.dto.request.CreateOrderRequest;
import com.test.rc.dto.response.OrderResponse;
import com.test.rc.entity.Order;
import com.test.rc.entity.Product;
import com.test.rc.exception.InsufficientStockException;
import com.test.rc.exception.ResourceNotFoundException;
import com.test.rc.repository.OrderRepository;
import com.test.rc.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;

	/**
	 * ============================================================
	 * CREATEORDER — ANTI RACE CONDITION
	 * ============================================================
	 *
	 * Mekanisme yang digunakan: PESSIMISTIC WRITE LOCK
	 *
	 * @Transactional memastikan semua operasi berada dalam satu
	 * transaksi database. Lock akan ditahan sampai transaksi commit.
	 *
	 * Isolation.READ_COMMITTED adalah default PostgreSQL dan sudah
	 * cukup untuk skenario ini karena kita mengandalkan row-level lock,
	 * bukan isolation level snapshot.
	 *
	 * Alur:
	 *   1. findByIdWithLock() → eksekusi SELECT ... FOR UPDATE
	 *      Jika ada transaksi lain yang sedang lock baris yang sama,
	 *      transaksi ini akan MENUNGGU atau timeout (5 detik per config)
	 *   2. Cek stok setelah mendapatkan lock (data sudah fresh dari DB)
	 *   3. Kurangi stok
	 *   4. Simpan Order
	 *   5. Commit → Lock dilepas
	 * ============================================================
	 */
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public OrderResponse createOrder(CreateOrderRequest request) {
		log.debug("Memproses order: productId={}, customer={}, qty={}",
				request.getProductId(), request.getCustomerName(), request.getQuantity());

		// ── STEP 1: Ambil produk dengan PESSIMISTIC LOCK ──────────────────
		// SQL yang dieksekusi: SELECT * FROM products WHERE id = ? FOR UPDATE
		// Transaksi lain yang mencoba SELECT ... FOR UPDATE pada baris yang
		// sama akan diblokir sampai transaksi ini selesai.
		Product product = productRepository.findByIdWithLock(request.getProductId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Produk dengan id " + request.getProductId() + " tidak ditemukan"));

		log.debug("Lock acquired untuk product id={}, stok saat ini={}",
				product.getId(), product.getStock());

		// ── STEP 2: Validasi stok (dibaca SETELAH lock diperoleh) ─────────
		// Data stok yang dibaca di sini dijamin fresh karena kita memegang lock.
		// Tidak mungkin ada transaksi lain yang sudah mengubah nilai ini
		// tanpa kita ketahui.
		if (product.getStock() < request.getQuantity()) {
			throw new InsufficientStockException(
					String.format("Stok tidak mencukupi untuk produk '%s'. Tersedia: %d, diminta: %d",
							product.getName(), product.getStock(), request.getQuantity())
			);
		}

		// ── STEP 3: Kurangi stok ─────────────────────────────────────────
		product.decreaseStock(request.getQuantity());
		productRepository.save(product);

		log.info("Stok dikurangi: product='{}', sisa stok={}", product.getName(), product.getStock());

		// ── STEP 4: Buat dan simpan order ─────────────────────────────────
		BigDecimal totalPrice = product.getPrice()
				.multiply(BigDecimal.valueOf(request.getQuantity()));

		Order order = Order.builder()
				.product(product)
				.customerName(request.getCustomerName())
				.quantity(request.getQuantity())
				.totalPrice(totalPrice)
				.status(Order.OrderStatus.CONFIRMED)
				.build();

		Order savedOrder = orderRepository.save(order);

		log.info("Order berhasil dibuat: id={}, customer={}, total={}",
				savedOrder.getId(), savedOrder.getCustomerName(), savedOrder.getTotalPrice());

		// ── STEP 5: Return response (lock dilepas saat commit) ───────────
		return toResponse(savedOrder);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll()
				.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Long id) {
		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Order dengan id " + id + " tidak ditemukan"));
		return toResponse(order);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByCustomer(String customerName) {
		return orderRepository.findByCustomerNameOrderByCreatedAtDesc(customerName)
				.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}

	private OrderResponse toResponse(Order o) {
		return OrderResponse.builder()
				.id(o.getId())
				.productId(o.getProduct().getId())
				.productName(o.getProduct().getName())
				.customerName(o.getCustomerName())
				.quantity(o.getQuantity())
				.totalPrice(o.getTotalPrice())
				.status(o.getStatus().name())
				.createdAt(o.getCreatedAt())
				.build();
	}
	
	@Transactional
	public OrderResponse cancelOrder(Long idOrder) {
		Order order = orderRepository.findFirstById(idOrder).orElseThrow(() -> new ResourceNotFoundException("Data order tidak ditemukan"));
		log.info("ORDER {}", order.getId());
		if (order.getStatus().equals(Order.OrderStatus.CANCELLED)) {
			throw new ResourceNotFoundException("Order sudah di cancel");
		}
		Product product = productRepository.findByIdWithLock(order.getProduct().getId()).orElse(null);
		
		if (product != null) {
			order.setStatus(Order.OrderStatus.CANCELLED);
			orderRepository.save(order);
			
			product.setStock(product.getStock() + order.getQuantity());
			productRepository.save(product);
		} else {
			throw new ResourceNotFoundException("Produk tidak ditemukan untuk order ini");
		}
		
		return toResponse(order);
	}
}