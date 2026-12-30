package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;

//Thymeleafの${sale.paidAt}は通常のJavaBeanのGetter(getPaidAt())を利用して値を取得する
@Getter
public class SalesSummaryDto {
	
	private final String orderId;
	private final LocalDateTime paidAt;
	private final String userName;
	private final Long userId;
	private final BigDecimal totalAmount;
	private final Integer status;
	
	public SalesSummaryDto(
				String orderId,
				LocalDateTime paidAt,
				String userName,
				Long userId,
				BigDecimal totalAmount,
				Integer status) {
			
			this.orderId = orderId;
			this.paidAt = paidAt;
			this.userName = userName;
			this.userId = userId;
			this.totalAmount = totalAmount;
			this.status = status;
	}

}
