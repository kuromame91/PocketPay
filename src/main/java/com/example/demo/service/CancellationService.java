package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.PaymentConfirmation;
import com.example.demo.model.Item;
import com.example.demo.model.ItemRepository;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PurchaseOrder;
import com.example.demo.model.PurchaseOrderDetail;
import com.example.demo.model.PurchaseOrderRepository;
import com.example.demo.model.SalesCancellation;
import com.example.demo.model.SalesCancellationRepository;
import com.example.demo.model.SalesHistory;
import com.example.demo.model.SalesHistoryRepository;
import com.example.demo.model.User;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;

import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class CancellationService {
	
	
	private final PurchaseOrderRepository purchaseOrderRepository;
	private final WalletRepository walletRepository;
	private final ItemRepository itemRepository;
	private final SalesHistoryRepository salesHistoryRepository;
	private final SalesCancellationRepository salesCancellationRepository;
		
	@Transactional
	public void cancel(
				String originalOrderId,
				Long operatorUserId,
				String operatorRole) {
		
		//①注文番号から注文IDを取得
		Long purchaseOrderId = parseOrderId(originalOrderId);
		
		//②注文をロック
		PurchaseOrder order = purchaseOrderRepository
				.findByIdForUpdate(purchaseOrderId)
				.orElseThrow(() ->
						new IllegalArgumentException("注文が見つかりません"));
		
		//決済完了状態を確認
		if (order.getStatus() != OrderStatus.PAID) {
			throw new IllegalArgumentException("取消できるのは決済完了した注文のみです。");
		}
		
		//③元の購入履歴を取得
		String orderId = "ORDER-" + order.getId();
		
		List<SalesHistory> histories =
				salesHistoryRepository.findByOrderIdOrderByIdAsc(orderId);
		
		if (histories.isEmpty()) {
				throw new IllegalArgumentException("購入履歴がみつかりません。");
		}
		
		//④購入者の取得
		User purchaser = histories.get(0).getUser();
		Long purchaserId = purchaser.getId();
		
		//購入履歴の整合性確認
		
		for (SalesHistory history : histories) {
			if (!Objects.equals(history.getUser().getId(), purchaserId)) {
				
				throw new IllegalArgumentException("購入履歴の購入者情報が一致しません。");
			}
			if (!Objects.equals(history.getStatus(), SalesHistory.STATUS_COMPLETED)) {
				
				throw new IllegalArgumentException("取消できない購入履歴が含まれています。");
			}
			
		}
		
		//⑤取消権限を確認
		validatePermission(operatorUserId, operatorRole, purchaser);
		
		//⑥二重取消を確認
		if (salesCancellationRepository.existsByOriginalOrderId(orderId)) {
			throw new IllegalArgumentException("この注文はすでに取消されています。");
		}
		
		//⑦Walletをロック（会員ID）
		Wallet wallet = walletRepository
				.findLockedByMemberId(purchaserId)
				.orElseThrow(() ->
					new IllegalArgumentException("ウォレットが見つかりません。"));
		
		//⑧商品ID順で取得
		List<PurchaseOrderDetail> details = order.getDetails()
				.stream()
				.sorted(Comparator.comparing(
						PurchaseOrderDetail::getItemId))
				.toList();
		
		//⑨Itemをロックして保持
		Map<Long, Item> lockedItems = new HashMap<>();
		
		for (PurchaseOrderDetail detail : details) {
				Long itemId = detail.getItemId();
				
				if (!lockedItems.containsKey(itemId)) {
					
					Item item = itemRepository
								.findByIdForUpdate(itemId)
								.orElseThrow(() ->
									new IllegalArgumentException("商品が見つかりません。"));
					
					lockedItems.put(itemId, item);
				}
		}
		
		//⑩Wallet残高を戻す
		wallet.setBalance(
				wallet.getBalance().add(order.getTotalAmount())
		);
		
		//⑪商品在庫を戻す
		for (PurchaseOrderDetail detail : details) {
			
			Item item = lockedItems.get(detail.getItemId());
			
			item.setStock(
						item.getStock() + detail.getQuantity()
			);
		}
		
		//⑫元の購入履歴を取消完了に変更
		for (SalesHistory history : histories) {
				history.setStatus(SalesHistory.STATUS_CANCEL_COMPLETED);
		}
		
		//⑬取消履歴を作成
		LocalDateTime canceledAt = LocalDateTime.now();
		
		SalesCancellation cancellation = new SalesCancellation();
		
		cancellation.setCancellationId("CANCEL-" + order.getId());
	
		cancellation.setOriginalOrderId(orderId);
		cancellation.setPurchaseOrder(order);
		
		cancellation.setUser(purchaser);
		cancellation.setUserName(purchaser.getName());
		cancellation.setTotalAmount(order.getTotalAmount());
		cancellation.setCanceledAt(canceledAt);
		
		salesCancellationRepository.save(cancellation);
		
		//⑭注文状態を取消済みに変更
		order.setStatus(OrderStatus.CANCELLED);
		
	}
	
	private Long parseOrderId(String orderId) {
		
		if (orderId == null || !orderId.matches("^ORDER-[0-9]+$")) {
				throw new IllegalArgumentException("注文番号が不正です。"); 
		}
		
		try {
			return Long.parseLong(
					orderId.substring("ORDER-".length()));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("注文が見つかりません。", e);
		}
		
	}
	
	private void validatePermission(
				Long operatorUserId,
				String operatorRole,
				User purchaser) {
		
		//ADMINはすべての注文を取消可能
		if ("ADMIN".equals(operatorRole)) {
			return;
		}
		
		//取消操作はADMIN・STAFF限定
		if(!"STAFF".equals(operatorRole)) {
			throw new IllegalArgumentException("取消権限がありません。");
		}
		
		//STAFFは自分自身、またはUSERの注文を取消可能
		boolean ownOrder = Objects.equals(operatorUserId, purchaser.getId());
		
		boolean userOrder = "USER".equals(purchaser.getRole());
		
		if (!ownOrder && !userOrder) {
			throw new AccessDeniedException("この注文を取消する権限がありません。");
		}
		
	}
	
	@Transactional(readOnly = true)
	public SalesCancellation findCancellationDetail(
	        String cancellationId,
	        Long operatorUserId,
	        String operatorRole) {

	    // ① 取消履歴を取得
	    SalesCancellation cancellation =
	            salesCancellationRepository
	                    .findByCancellationId(cancellationId)
	                    .orElseThrow(() ->
	                            new IllegalArgumentException(
	                                    "取消履歴が見つかりません。"));

	    // ② 購入者を取得
	    User purchaser = cancellation.getUser();

	    // ③ 閲覧権限を確認
	    boolean canView =
	            "ADMIN".equals(operatorRole)
	            || Objects.equals(
	                    operatorUserId, purchaser.getId())
	            || ("STAFF".equals(operatorRole)
	                    && "USER".equals(purchaser.getRole()));

	    if (!canView) {
	        throw new AccessDeniedException(
	                "この取消履歴を閲覧する権限がありません。");
	    }

	    return cancellation;
	}
}
