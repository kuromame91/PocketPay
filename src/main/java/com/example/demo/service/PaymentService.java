package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.PaymentConfirmation;
import com.example.demo.model.Item;
import com.example.demo.model.ItemRepository;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PurchaseOrder;
import com.example.demo.model.PurchaseOrderDetail;
import com.example.demo.model.PurchaseOrderRepository;
import com.example.demo.model.SalesHistory;
import com.example.demo.model.SalesHistoryRepository;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;

import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class PaymentService {
	
	
	private final PurchaseOrderRepository purchaseOrderRepository;
	private final WalletRepository walletRepository;
	private final ItemRepository itemRepository;
	private final SalesHistoryRepository salesHistoryRepository;
		
	@Transactional(readOnly = true)
	public PaymentConfirmation confirm(
				String token,
				String loginId) {
		
		PurchaseOrder order = purchaseOrderRepository
				.findByTokenWithDetails(token)
				.orElseThrow(() ->
						new IllegalArgumentException("注文が見つかりません。")
				);
		
		validatePendingOrder(order);
		
		
		Wallet wallet = walletRepository.findByUser_LoginId(loginId)
					.orElseThrow(() ->
					new IllegalArgumentException("ウォレットが見つかりません。")
					);
		
		BigDecimal balanceAfter = wallet.getBalance()
					.subtract(order.getTotalAmount());
		
		boolean canPay = wallet.getBalance()
					.compareTo(order.getTotalAmount()) >= 0;
					
		return new PaymentConfirmation(
						order,
						wallet,
						balanceAfter,
						canPay
		);
	}
	
	@Transactional
	public boolean execute(String token, String loginId) {
		
		//注文をロックし、二重決済を防ぐ
		PurchaseOrder order = purchaseOrderRepository
				.findByTokenForUpdate(token)
				.orElseThrow(() ->
					new IllegalArgumentException("注文が見つかりません。")
				);
		
	    if (order.getStatus() != OrderStatus.PENDING) {
	        throw new IllegalArgumentException(
	                "この注文はすでに利用済みです。"
	        );
	    }

	    if (order.getExpiresAt().isBefore(LocalDateTime.now())) {
	        order.setStatus(OrderStatus.EXPIRED);
	        purchaseOrderRepository.save(order);

	        // throwするとトランザクションがロールバックされるため、
	        // falseを返して正常終了させる
	        return false;
	    }
		
		validatePendingOrder(order);
		
		//購入者のウォレットをロック
		Wallet wallet = walletRepository.findByLoginIdForUpdate(loginId)
				.orElseThrow(() -> 
					new IllegalArgumentException("ウォレットが見つかりません。")
				);
		
		if (wallet.getBalance().compareTo(order.getTotalAmount()) <0) {
				throw new IllegalArgumentException("残高が不足しています。");
		}
		
		//商品ID順にロックし、複数決済時の競合を減らす
		List<PurchaseOrderDetail> details = order.getDetails().stream()
				.sorted(Comparator.comparing(PurchaseOrderDetail::getItemId))
				.toList();
		
		for (PurchaseOrderDetail detail : details) {
			Item item = itemRepository.findByIdForUpdate(detail.getItemId())
					.orElseThrow(() -> 
						new IllegalArgumentException("商品が見つかりません。")
					);
			
			if (item.getStock() < detail.getQuantity()) {
				throw new IllegalArgumentException(
							item.getName() + "の在庫が不足しています。"
				);
			}
		}
		
		
		//ここから実際の更新処理
		wallet.setBalance(
				wallet.getBalance().subtract(order.getTotalAmount())
		);
		
		//注文全体で共通の決済日時を取得
		LocalDateTime paidAt = LocalDateTime.now();
		order.setPaidAt(paidAt);
		
		for (PurchaseOrderDetail detail : details) {
			Item item = itemRepository.findByIdForUpdate(detail.getItemId())
						.orElseThrow(() ->
								new IllegalArgumentException("商品が見つかりません。")
						);
			
			item.setStock(item.getStock() - detail.getQuantity());
			
			SalesHistory history = new SalesHistory();
			history.setOrderId("ORDER-" + order.getId());
			history.setStatus(SalesHistory.STATUS_COMPLETED);
			history.setUser(wallet.getUser());
			history.setUserName(wallet.getUser().getName());
			history.setJan(detail.getJan());
			history.setName(detail.getName());
			history.setAmount(detail.getAmount());
			history.setTax(detail.getTax());
			history.setQuantity(detail.getQuantity());

			//注文内の商品すべて同じ決済日時にする
			history.setPaidAt(paidAt);
			
			salesHistoryRepository.save(history);
		}
		
		order.setStatus(OrderStatus.PAID);
		
		return true;
	}
	
	//注文を取得するメソッド
	@Transactional(readOnly = true)
	public PurchaseOrder findOrderByToken(String token) {
		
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
	
	@Transactional(readOnly = true)
	public PurchaseOrder findPaidOrder(String token) {
		PurchaseOrder order = purchaseOrderRepository
				.findByTokenWithDetails(token)
				.orElseThrow(() ->
					new IllegalArgumentException("注文が見つかりません。")
				);
		
		if (order.getStatus() != OrderStatus.PAID) {
			throw new IllegalArgumentException("この注文は決済完了していません。");
		}
		
		return order;
	}

	private void validatePendingOrder(PurchaseOrder order) {
		
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new IllegalArgumentException("この注文がすでに利用済みです。");
		}
		
		if (order.getExpiresAt().isBefore(LocalDateTime.now())) {
			throw new IllegalArgumentException("QRコードの有効期限が切れています。");
		}
	}
}
