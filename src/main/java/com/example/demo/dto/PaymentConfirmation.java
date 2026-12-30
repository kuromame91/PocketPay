package com.example.demo.dto;

import java.math.BigDecimal;

import com.example.demo.model.PurchaseOrder;
import com.example.demo.model.Wallet;

public record PaymentConfirmation(
			PurchaseOrder order,
			Wallet wallet,
			BigDecimal balanceAfter,
			boolean canPay
) {
}
