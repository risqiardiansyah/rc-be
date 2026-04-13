package com.test.rc.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
	private Long id;
	private Long productId;
	private String productName;
	private String customerName;
	private Integer quantity;
	private BigDecimal totalPrice;
	private String status;
	private LocalDateTime createdAt;
}
