package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class SalesDetailDto {
	
	private final String orderId;
	private final LocalDateTime paidAt;
	private final String userName;
	
	private final String jan;
	private final String name;
	private final Integer quantity;
	private final BigDecimal amount;
	private final Integer tax;
	private final BigDecimal subtotal;

	private final Integer status;
	
	public SalesDetailDto(
				String orderId,
				LocalDateTime paidAt,
				String userName,
				String jan,
				String name,
				Integer quantity,
				BigDecimal amount,
				Integer tax,
				BigDecimal subtotal,
				Integer status) {
			
			this.orderId = orderId;
			this.paidAt = paidAt;
			this.userName = userName;
			this.jan = jan;
			this.name = name;
			this.quantity = quantity;
			this.amount = amount;
			this.tax = tax;
			this.subtotal = subtotal;
			this.status = status;
	}

}
