package com.example.demo.controller;


import java.util.Map;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.PaymentConfirmation;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PurchaseOrder;
import com.example.demo.service.PaymentService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {
	
	private final PaymentService paymentService;
	
	
	//PCから決済状態を確認する(ポーリング)
	@GetMapping("/status/{token}")
	@ResponseBody
	public Map<String, String> checkPaymentStatus(
				@PathVariable String token) {
		
		//注文状態を確認
		PurchaseOrder order = paymentService.findOrderByToken(token);
	
		return Map.of(
				"status", order.getStatus().name()
		);
				
	}
	
	//スマホ側：注文内容・残高の確認画面
	@GetMapping("/confirm/{token}")
	public String showConfirm(
				@PathVariable String token,
				Authentication authentication,
				Model model,
				RedirectAttributes redirectAttributes,
				HttpServletResponse response) {
		
		//ブラウザのキャッシュを禁止
		response.setHeader(
				"Cache-Control", 
				"no-store, no-cache, must-revalidate, max-age=0");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		
		try {
			//String loginId = authentication.getName();
			
			PurchaseOrder order = paymentService.findOrderByToken(token);
			
			// すでに決済済みなら完了画面へ
	        if (order.getStatus() == OrderStatus.PAID) {
	            return "redirect:/payment/complete/" + token;
	        }

	        // 取消済みなら購入画面へ
	        if (order.getStatus() == OrderStatus.CANCELLED) {
	            redirectAttributes.addFlashAttribute(
	                    "errorMessage",
	                    "この注文は取消済みです。"
	            );
	            
	            return "redirect:/purchase";
	        }
	            
	        //有効期限切れなら購入画面へ
	         if (order.getStatus() == OrderStatus.EXPIRED) {
	             redirectAttributes.addFlashAttribute(
	                     "errorMessage",
	                     "このQRコードは有効期限切れです。"
	             );

	            return "redirect:/purchase";
	        }

	        // 既存の決済確認処理
	        PaymentConfirmation confirmation =
	                paymentService.confirm(token, authentication.getName());
			
			model.addAttribute("order", confirmation.order());
			model.addAttribute("wallet", confirmation.wallet());
			model.addAttribute(
						"balanceAfter",
						confirmation.balanceAfter()
			);
			model.addAttribute("canPay", confirmation.canPay());
			
			return "payment/confirm";
			
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage()
			);
			
			return "redirect:/purchase";
		}
	}
	
	//スマホ側：「決済する」ボタンで実行する処理
	
	@PostMapping("/execute/{token}")
	public String executePayment(
			@PathVariable String token,
			Authentication authentication,
			//Model model,
			RedirectAttributes redirectAttributes) {
		
		try {
			//String loginId = authentication.getName();
			
			paymentService.execute(token, authentication.getName());
			
			boolean completed =
			        paymentService.execute(token, authentication.getName());

			if (!completed) {
			    redirectAttributes.addFlashAttribute(
			            "errorMessage",
			            "QRコードの有効期限が切れています。"
			    );

			    return "redirect:/purchase";
			}
			
			//POST後はリダイレクトすることで、更新時の二重決済を防ぐ
			return "redirect:/payment/complete/" + token;
			
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage()
			);
			
			return "redirect:/payment/confirm/" + token;
		}
		
	}
	
	//決済完了画面はリダイレクト先なので、@GetMappingにする
	@GetMapping("/complete/{token}")
	public String showComplete(
				@PathVariable String token,
				@RequestParam(required = false) String source,
				Model model,
				RedirectAttributes redirectAttributes) {
		
		try {
			PurchaseOrder order = paymentService.findPaidOrder(token);
			
			
			
			model.addAttribute("order", order);
			model.addAttribute("isPc", "pc".equals(source));
			
			return "payment/complete";
		
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirectAttributes.addFlashAttribute(
					"errorMessage", e.getMessage()
			);
			
			return "redirect:/purchase";
		}
	}
	
}
