package com.example.demo.controller;

import java.net.URI;


import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


//HTTPリクエストを受け取る・Viewを返す
@Controller

public class LoginController {
	
	/*
	private final RequestCache requestCache;
	
	// コンストラクタを追加
	public LoginController(RequestCache requestCache) {
		this.requestCache = requestCache;
	}
	*/
	
	//ログインエラー発生時
	@GetMapping("/login")
	public String showLogin() {
		return "login";
	}
	
	/*
	/membersにアクセスすると、実行される
	@GetMapping("/login")
	public String showLogin(
			HttpServletRequest request, 
			HttpServletResponse response,
			@RequestParam(required = false) String target,
			Model model) {
		
		// デフォルトはマイページ
		String pageTitle = "マイページ";
		
		//マイページから来た場合は、古いSavedRequestを削除
		if("mypage".equals(target)) {
			requestCache.removeRequest(request, response);
		} else {
			//決済画面から来た場合
			SavedRequest savedRequest =
					requestCache.getRequest(request, response);
		
			if (savedRequest != null) {
				String path = URI.create(savedRequest.getRedirectUrl()).getPath();
			
				if (path.equals("/payment") 
						|| path.startsWith("/payment/")) {
					pageTitle = "決済";
				} else if (path.equals("/stores")
						|| path.startsWith("/stores/")) {
					pageTitle = "店舗管理";
				}
			}	
		}
		
		model.addAttribute("pageTitle", pageTitle);
		
		return "index";
		
	}
	*/
	
}
