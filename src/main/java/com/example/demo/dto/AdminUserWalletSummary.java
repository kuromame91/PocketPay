package com.example.demo.dto;

import java.math.BigDecimal;

public record AdminUserWalletSummary(
			Long id,
			String loginId,
			String name,
			BigDecimal balance
) {
}
