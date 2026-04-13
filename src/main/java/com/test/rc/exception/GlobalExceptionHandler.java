package com.test.rc.exception;

import com.test.rc.dto.response.ApiResponse;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PessimisticLockException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	/**
	 * Resource tidak ditemukan → 404
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
		log.warn("Resource not found: {}", ex.getMessage());
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(ApiResponse.error(ex.getMessage()));
	}

	/**
	 * Stok tidak cukup → 409 Conflict
	 */
	@ExceptionHandler(InsufficientStockException.class)
	public ResponseEntity<ApiResponse<Void>> handleInsufficientStock(InsufficientStockException ex) {
		log.warn("Insufficient stock: {}", ex.getMessage());
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(ApiResponse.error(ex.getMessage()));
	}

	/**
	 * ============================================================
	 * RACE CONDITION — Pessimistic Lock Timeout
	 * ============================================================
	 * Ketika 2 request bersamaan mencoba lock baris yang sama,
	 * salah satunya akan menerima LockTimeoutException setelah
	 * melewati batas waktu tunggu yang dikonfigurasi.
	 *
	 * Response 409 Conflict memberi tahu client bahwa pemesanan
	 * tidak bisa diproses saat ini, dan mereka bisa coba lagi.
	 * ============================================================
	 */
	@ExceptionHandler({
			PessimisticLockException.class,
			LockTimeoutException.class,
			PessimisticLockingFailureException.class
	})
	public ResponseEntity<ApiResponse<Void>> handleLockTimeout(Exception ex) {
		log.warn("Lock timeout atau pessimistic lock conflict: {}", ex.getMessage());
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(ApiResponse.error(
						"Pemesanan sedang diproses oleh request lain. Silakan coba beberapa saat lagi."
				));
	}

	/**
	 * Validasi request body → 400 Bad Request
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
		String errors = ex.getBindingResult().getFieldErrors().stream()
				.map(FieldError::getDefaultMessage)
				.collect(Collectors.joining(", "));
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(ApiResponse.error("Validasi gagal: " + errors));
	}

	/**
	 * IllegalStateException (dari entity method) → 409
	 */
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ApiResponse<Void>> handleIllegalState(IllegalStateException ex) {
		log.warn("Illegal state: {}", ex.getMessage());
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(ApiResponse.error(ex.getMessage()));
	}

	/**
	 * Exception lain yang tidak tertangkap → 500
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
		log.error("Unexpected error: ", ex);
		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ApiResponse.error("Terjadi kesalahan internal server."));
	}
}
