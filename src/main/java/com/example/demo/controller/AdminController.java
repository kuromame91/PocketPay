package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.UserService;
import com.example.demo.service.WalletService;

import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequiredArgsConstructor
public class AdminController {
	
	private final UserService userService;
	private final WalletService walletService;
	
	// 管理者画面・会員一覧
	@GetMapping("/admin")
	public String menuAdmin(Model model) {
		
		model.addAttribute(
				"users",
				userService.findUsersWithBalance()
		);
		
		return "index";
	}
	
	@GetMapping("/admin/users")
	public String showAdmin(Model model) {
		
		model.addAttribute(
				"users",
				userService.findUsersWithBalance()
		);
		
		return "admin";
	}
	
	// 会員情報変更画面
	@GetMapping("/admin/users/{id}/edit")
	public String editUser(
				@PathVariable Long id,
				Model model) {
		
		model.addAttribute("user", userService.findUserById(id));
		model.addAttribute("balance", walletService.getBalanceByUserId(id));
		
		return "admin-user-edit";
	}
	
	// 会員情報更新
	@PostMapping("/admin/users/{id}/edit")
	public String updateUser(
				@PathVariable Long id,
				@RequestParam String name,
				@RequestParam BigDecimal balance){
		
		userService.updateUserAndBalance(id, name, balance);
		
		return "redirect:/admin/users";
	}
	
}
