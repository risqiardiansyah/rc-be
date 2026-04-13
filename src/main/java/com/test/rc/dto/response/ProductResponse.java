package com.test.rc.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
	private Long id;
	private String name;
	private BigDecimal price;
	private Integer stock;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
