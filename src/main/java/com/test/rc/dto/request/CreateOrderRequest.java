package com.test.rc.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {

	@NotNull(message = "Product ID tidak boleh null")
	private Long productId;

	@NotBlank(message = "Nama customer tidak boleh kosong")
	private String customerName;

	@NotNull(message = "Quantity tidak boleh null")
	@Min(value = 1, message = "Quantity minimal 1")
	private Integer quantity;
}
