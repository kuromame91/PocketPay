package com.example.demo.controller;

import java.math.BigDecimal;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.ChargeRequestStatus;
import com.example.demo.model.User;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;
import com.example.demo.service.UserService;
import com.example.demo.service.WalletService;

import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequiredArgsConstructor
public class MyAccountController {
	
	private final UserService userService;
	private final WalletService walletService;
	private final WalletRepository walletRepository;
	
	@GetMapping("/my-account")
	public String showMyAccount(Authentication authentication, Model model) {
		
		String loginId = authentication.getName();	

	    // Walletを取得
	    Wallet wallet = walletRepository
	            .findByUser_LoginId(loginId)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "ウォレットが見つかりません。"));

	    // 既存のModel設定
	    User account = userService.findByLoginId(loginId);
	    model.addAttribute("account", account);
	    model.addAttribute("wallet", wallet);
	    model.addAttribute("balance", wallet.getBalance());

	    // 今回追加する処理
	    model.addAttribute(
	            "hasPendingChargeRequest",
	            wallet.getChargeRequestStatus()
	                    == ChargeRequestStatus.PENDING
	    );

	    model.addAttribute(
	            "requestStatus",
	            wallet.getChargeRequestStatus() == null
	                    ? null
	                    : wallet.getChargeRequestStatus().name()
	    );

	    return "my-account";
	}
	
	@PostMapping("/my-account/name")
	public String updateName(
			@RequestParam String name,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {
		
		try {
			userService.updateName(
						authentication.getName(), name
					);
			
			redirectAttributes.addFlashAttribute(
						"nameMessage", "名前を変更しました。"
			);
			
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("nameError", e.getMessage());
		}
		
		return "redirect:/my-account";
	}
	
	
	@PostMapping("/my-account/password")
	public String changePassword(
			@RequestParam String currentPassword,
			@RequestParam String newPassword,
			@RequestParam String confirmPassword,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {
		
		try {
			userService.changePassword(
						authentication.getName(),
						currentPassword,
						newPassword,
						confirmPassword
					);
			
			redirectAttributes.addFlashAttribute(
						"passwordMessage", "パスワードを変更しました。"
			);
			
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("passwordError", e.getMessage());
		}
		
		return "redirect:/my-account";
	}	
	
	@PostMapping("/my-account/charge")
	public String charge(
	        @RequestParam BigDecimal amount,
	        Authentication authentication,
	        RedirectAttributes redirectAttributes) {

	    try {

	        walletService.charge(
	                authentication.getName(),
	                amount
	        );

	        redirectAttributes.addFlashAttribute(
	                "chargeMessage",
	                "チャージが完了しました。"
	        );

	    } catch (IllegalArgumentException e) {

	        redirectAttributes.addFlashAttribute(
	                "chargeError",
	                e.getMessage()
	        );
	    }

	    return "redirect:/my-account";
	}
}