package com.test.rc.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateProductRequest {

	@NotBlank(message = "Nama produk tidak boleh kosong")
	private String name;

	@NotNull(message = "Harga tidak boleh null")
	@DecimalMin(value = "0.01", message = "Harga minimal 0.01")
	private BigDecimal price;

	@NotNull(message = "Stok tidak boleh null")
	@Min(value = 0, message = "Stok tidak boleh negatif")
	private Integer stock;
}
