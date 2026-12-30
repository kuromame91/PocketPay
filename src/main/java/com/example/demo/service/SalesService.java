package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.SalesDetailDto;
import com.example.demo.dto.SalesListDto;
import com.example.demo.dto.SalesSummaryDto;
import com.example.demo.model.SalesHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

//ユーザID・ロールをRepositoryに渡す
public class SalesService {
	
	private final SalesHistoryRepository salesHistoryRepository;
	
	@Transactional(readOnly = true)
	public List<SalesSummaryDto> findSalesSummary(
				Long userId,
				String role,
				LocalDateTime startDate,
				LocalDateTime endDate) {
		
		return salesHistoryRepository.findSalesSummary(
					userId, role, startDate, endDate);
	}
	
	@Transactional(readOnly = true)
	public BigDecimal calculateTotalSales(
				Long userId,
				String role,
				LocalDateTime startDate,
				LocalDateTime endDate) {
		
		return salesHistoryRepository.calculateTotalSales(
				userId, role, startDate, endDate);
	}
	
	@Transactional(readOnly = true)
	public Long countCompletedOrders(
				Long userId,
				String role,
				LocalDateTime startDate,
				LocalDateTime endDate) {
		
		return salesHistoryRepository.countCompletedOrders(
				userId, role, startDate, endDate);
	}
	
	@Transactional(readOnly = true)
	public List<SalesDetailDto> findSalesDetails(
				String orderId,
				Long userId,
				String role) {
		
		return salesHistoryRepository.findSalesDetails(
				orderId, userId, role);
	}
	
	@Transactional(readOnly = true)
	public List<SalesListDto> findSalesList(
				Long userId,
				String role,
				LocalDateTime startDate,
				LocalDateTime endDate) {
		
		
		//①元の購入履歴を取得
		List<SalesListDto> orderRows =
					salesHistoryRepository.findOrderRowsForSalesList(userId, role, startDate, endDate);
		
		//②取消履歴を取得
		List<SalesListDto> cancellationRows =
				salesHistoryRepository.findCancellationRowsForSalesList(userId, role, startDate, endDate);
		
		//③2つの結果を結合
		List<SalesListDto> salesList = new ArrayList<>(orderRows);
		salesList.addAll(cancellationRows);
		
		//④日時の降順で並び替える
		salesList.sort(
						Comparator.comparing(
									SalesListDto::getDisplayDate,
									Comparator.nullsLast(Comparator.reverseOrder())
								)
				);
		
		return salesList;
	}

}
