package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class SalesListDto {
	
	//一番に表示する番号
	// ORDER-** または CANCEL-**
	private final String recordId;

	//元の注文番号
	//詳細画面を開くために仕様
	private final String orderId;
	
	//決済日時または取消日時
	private final LocalDateTime displayDate;
	
	private final String userName;
	private final Long userId;
	private final BigDecimal totalAmount;
	
	//SalesHistoryの状態
	private final Integer status;
	
	//ORDERまたはCANCELLATION
	private final String recordType;
	
	
	
	public SalesListDto(
				String recordId,
				String orderId,
				LocalDateTime displayDate,
				String userName,
				Long userId,
				BigDecimal totalAmount,
				Integer status,
				String recordType) {
			
			this.recordId = recordId;
			this.orderId = orderId;
			this.displayDate = displayDate;
			this.userName = userName;
			this.userId = userId;
			this.totalAmount = totalAmount;
			this.status = status;
			this.recordType = recordType;
			
	}

}
