package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Item;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PurchaseOrder;
import com.example.demo.model.PurchaseOrderDetail;
import com.example.demo.model.PurchaseOrderRepository;

import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class PurchaseOrderService {
	
	
	private final PurchaseOrderRepository purchaseOrderRepository;
	private final ItemService itemService;
	//private final PurchaseOrderService purchaseOrderservice;
		
	//ログイン会員の残高取得
	@Transactional
	public PurchaseOrder createPendingOrder(Map<Long, Integer> cart) {
		
		if (cart == null || cart.isEmpty()) {
			throw new IllegalArgumentException("カートに商品がありません");
		}
		
		PurchaseOrder order = new PurchaseOrder();
		order.setToken(UUID.randomUUID().toString().replace("-", ""));
		order.setStatus(OrderStatus.PENDING);
		order.setExpiresAt(LocalDateTime.now().plusMinutes(10));
		
		BigDecimal totalAmount = BigDecimal.ZERO;
		
		for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
			Item item = itemService.findItemById(entry.getKey());
			Integer quantity = entry.getValue();
			
			if (quantity == null || quantity < 1) {
				throw new IllegalArgumentException("数量が不正です。");
			}
			
			if (quantity > item.getStock()) {
				throw new IllegalArgumentException(
						item.getName() + " の在庫が不足しています。"
				);
			}
			
			BigDecimal subtotal = item.getAmount()
					.multiply(BigDecimal.valueOf(quantity));
			
			PurchaseOrderDetail detail = new PurchaseOrderDetail();
			detail.setItemId(item.getId());
			detail.setJan(item.getJan());
			detail.setName(item.getName());
			detail.setAmount(item.getAmount());
			detail.setTax(item.getTax());
			detail.setQuantity(quantity);
			detail.setSubtotal(subtotal);
			
			order.addDetail(detail);
			totalAmount = totalAmount.add(subtotal);
		}
		
		order.setTotalAmount(totalAmount);
		
		return purchaseOrderRepository.save(order);
	}
	
	@Transactional
	public PurchaseOrder findByToken(String token) {
		PurchaseOrder order = purchaseOrderRepository
	            .findByToken(token)
	            .orElseThrow(() ->
	                    new IllegalArgumentException("注文が見つかりません。")
	            );

	    if (order.getStatus() == OrderStatus.PENDING
	            && order.getExpiresAt().isBefore(LocalDateTime.now())) {

	        order.setStatus(OrderStatus.EXPIRED);
	        purchaseOrderRepository.save(order);
	    }

	    return order;
	}
	

}
