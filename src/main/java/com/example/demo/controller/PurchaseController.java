package com.example.demo.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.CartLine;
import com.example.demo.model.Item;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PurchaseOrder;
import com.example.demo.service.ItemService;
import com.example.demo.service.PurchaseOrderService;
import com.example.demo.service.QrCodeService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequestMapping("/purchase")
@RequiredArgsConstructor
public class PurchaseController {
	
	private final ItemService itemService;
	private static final String CART_KEY = "purchaseCart";
	
	private final PurchaseOrderService purchaseOrderService;
	private final QrCodeService qrCodeService;
	
	//商品一覧・カート表示
	@GetMapping
	public String showPurchaseItems(Model model, 
			HttpSession session) {
		
		model.addAttribute("items", itemService.findAvailableItems());
		
		Map<Long, Integer> cart = getCart(session);
		
		List<CartLine> cartLines = new ArrayList<>();
		BigDecimal totalAmount = BigDecimal.ZERO;
		
		for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
			
			Item item;
			
			try {
				item = itemService.findItemById(entry.getKey());
			} catch (IllegalArgumentException e) {
				continue;
			}
		
		
		Integer quantity = entry.getValue();
		
		BigDecimal subtotal = item.getAmount()
				.multiply(BigDecimal.valueOf(quantity));
		
		CartLine line = new CartLine(
					item.getId(),
					item.getJan(),
					item.getName(),
					item.getAmount(),
					quantity,
					subtotal
				);
		
				cartLines.add(line);
				totalAmount = totalAmount.add(subtotal);
		}
		
		model.addAttribute("cartLines", cartLines);
		model.addAttribute("totalAmount", totalAmount);
		
		return "purchase/items";
	}
	
	//カードに商品を追加
	@PostMapping("/cart/add")
	public String addCart(
				@RequestParam Long itemId,
				@RequestParam Integer quantity,
				HttpSession session,
				RedirectAttributes redirectAttributes) {
		
		if (quantity == null || quantity < 1) {
			redirectAttributes.addFlashAttribute(
					"errorMessage", "数量は1以上で指定してください。"
			);
			
			return "redirect:/purchase";
		}
		
		try {
			Item item = itemService.findItemById(itemId);
			
			Map<Long, Integer> cart = getCart(session);
			
			int currentQuantity = cart.getOrDefault(itemId, 0);
			int newQuantity = currentQuantity + quantity;
			
			if (newQuantity > item.getStock()) {
				redirectAttributes.addFlashAttribute(
						"errorMessage",
						"在庫数を超えています。現在の在庫：" + item.getStock()
			   );
				return "redirect:/purchase";
			}
			
			cart.put(itemId, newQuantity);
			
			redirectAttributes.addFlashAttribute(
					"successMessage", "カートに追加しました。"
			);
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute(
						"errorMessage", e.getMessage()
			);
		}
		
		return "redirect:/purchase";
	}
	
	//カートから商品を削除
	@PostMapping("/cart/remove")
	public String removeCart(
				@RequestParam Long itemId,
				HttpSession session,
				RedirectAttributes redirectAttributes) {
		
		Map<Long, Integer> cart = getCart(session);
		
		cart.remove(itemId);
		
		redirectAttributes.addFlashAttribute(
				"successMessage", "商品をカートから削除しました。"
		);
		
		return "redirect:/purchase";
	}
	
	@PostMapping("/cart/clear")
	public String clearCart(
				HttpSession session,
				RedirectAttributes redirectAttributes) {
		
		getCart(session).clear();
		
		redirectAttributes.addFlashAttribute(
				"successMessage", "カートを空にしました。"
		);
		
		return "redirect:/purchase";
	}
	
	//カートから注文を作成し、QR表示画面へ移動
	@PostMapping("/qr")
	public String createQr(
				HttpSession session,
				RedirectAttributes redirectAttributes) {
	
		try {
				PurchaseOrder order =
						purchaseOrderService.createPendingOrder(getCart(session));
				
				//注文保存に成功した後でカートを空にする
				getCart(session).clear();
				
				return "redirect:/purchase/qr/" + order.getToken();
				
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute(
						"errorMessage", e.getMessage()
			);
			
			return "redirect:/purchase";
		}
	}
	
	//QRコードを画面に表示
	@GetMapping("/qr/{token}")
	public String showQr(
				@PathVariable String token,
				Model model,
				RedirectAttributes redirectAttributes) {
		
		try {
			PurchaseOrder order = purchaseOrderService.findByToken(token);
			
			if (order.getStatus() != OrderStatus.PENDING
					|| order.getExpiresAt().isBefore(LocalDateTime.now())) {
				
				redirectAttributes.addFlashAttribute(
						"errorMessage",
						"このQRコードは利用できません。"
				);
				
				return "redirect:/purchase";
			}
			
			String confirmUrl = appBaseUrl.replaceAll("/$", "") 
						+ "/payment/confirm/" + order.getToken();
			
			String qrImage = qrCodeService.createPngBase64(confirmUrl);
			
			model.addAttribute("order", order);
			model.addAttribute("confirmUrl", confirmUrl);
			model.addAttribute("qrImage", qrImage);
			
			return "purchase/qr";
		
		} catch (IllegalArgumentException e) {

			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage()
			);
		
			return "redirect:/purchase";
		}
	}
	
	//セッションからカートを取得
	@SuppressWarnings("unchecked")
	private Map<Long, Integer> getCart(HttpSession session) {
		
		Map<Long, Integer> cart =
				(Map<Long, Integer>) session.getAttribute(CART_KEY);
		
		if (cart == null) {
			cart = new LinkedHashMap<>();
			session.setAttribute(CART_KEY, cart);
		}
		
		return cart;
	}
		
	@Value("${app.base-url}")
	private String appBaseUrl;
}
