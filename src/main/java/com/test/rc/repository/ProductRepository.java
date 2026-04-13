package com.test.rc.repository;

import com.test.rc.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	/**
	 * ============================================================
	 * KUNCI ANTI RACE CONDITION — PESSIMISTIC WRITE LOCK
	 * ============================================================
	 *
	 * @Lock(LockModeType.PESSIMISTIC_WRITE) menyebabkan Hibernate
	 * menambahkan "FOR UPDATE" pada SQL yang dieksekusi:
	 *
	 *   SELECT * FROM products WHERE id = ? FOR UPDATE
	 *
	 * Efeknya:
	 * - Baris di database di-LOCK sampai transaksi selesai (commit/rollback)
	 * - Transaksi lain yang coba mengakses baris yang sama akan MENUNGGU
	 *   atau langsung gagal (tergantung konfigurasi timeout)
	 *   T2: mendapat lock, 
	 * - Menjamin hanya SATU transaksi yang bisa mengubah stok pada satu waktu
	 *
	 * Skenario race condition (stok = 1, 2 request bersamaan):
	 *   T1: findByIdWithLock(1) → dapat lock, lihat stock=1
	 *   T2: findByIdWithLock(1) → MENUNGGU (lock oleh T1)
	 *   T1: stock-- → stock=0, commit → LOCK DILEPASlihat stock=0 → GAGAL (stok habis)
	 * ============================================================
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Product p WHERE p.id = :id")
	Optional<Product> findByIdWithLock(@Param("id") Long id);
}