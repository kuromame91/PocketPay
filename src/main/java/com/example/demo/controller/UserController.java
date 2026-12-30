package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.UserService;

import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequiredArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@GetMapping("/users/new")
	public String showRegistrationForm() {
		return "user-form";
	}
	
	@PostMapping("/users")
	public String register(
			@RequestParam String userId,
			@RequestParam String name,
			@RequestParam String password,
			@RequestParam String confirmPassword,
			Model model) {
		
		if(!password.equals(confirmPassword)) {
			model.addAttribute(
						"error",
						"パスワードと確認用パスワードが一致しません。"
					);
			
			model.addAttribute("userId", userId);
			model.addAttribute("name", name);
			
			return "user-form";
			
		}
		
		try {
			userService.register(userId, name, password);
		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			return "user-form";
		}
		
		return "redirect:/login?registered";
	}
	

}
