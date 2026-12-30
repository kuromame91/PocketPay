package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CartLine {
	
	private Long itemId;
	
	private String jan;
	
	private String name;
	
	private BigDecimal amount;
	
	private Integer quantity;
	
	//商品ごとの小計
	private BigDecimal subtotal;
	
	
}
