package com.example.demo.controller;



import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.service.ChargeRequestService;
import com.example.demo.service.UserService;
import com.example.demo.service.WalletService;

import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequiredArgsConstructor
public class HomeController {
	
	private final ChargeRequestService chargeRequestService;
	
	// **/membersにアクセスすると、実行される
	@GetMapping("/")
	public String showHome(Authentication authentication, Model model) {
		
		if (authentication == null 
				|| authentication instanceof AnonymousAuthenticationToken) {
			
			return "login";
		}
		// ADMINかどうか確認
	    boolean isAdmin = authentication.getAuthorities()
	            .stream()
	            .anyMatch(authority ->
	                    authority.getAuthority().equals("ROLE_ADMIN"));

	    // ADMINの場合だけチャージ依頼を取得
	    if (isAdmin) {
	        model.addAttribute(
	                "chargeRequests",
	                chargeRequestService.findPendingRequests()
	        );
	    }
	    
	    
		return "index";
		
	}

}
