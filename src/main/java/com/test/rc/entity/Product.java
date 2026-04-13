package com.test.rc.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	/**
	 * Jumlah stok tersedia.
	 * Field ini akan di-lock secara pessimistic ketika ada proses pemesanan
	 * untuk mencegah race condition.
	 */
	@Column(nullable = false)
	private Integer stock;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	/**
	 * Method untuk mengurangi stok setelah validasi.
	 * Melempar exception jika stok tidak mencukupi.
	 */
	public void decreaseStock(int quantity) {
		if (this.stock < quantity) {
			throw new IllegalStateException(
					"Stok tidak mencukupi. Stok tersedia: " + this.stock + ", diminta: " + quantity
			);
		}
		this.stock -= quantity;
	}
}
