package com.example.demo.security;

import java.io.IOException;
import java.net.URI;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
public class RoleBasedAuthenticationSuccessHandler 
			extends SavedRequestAwareAuthenticationSuccessHandler{
		//※１　implements AuthenticationSuccessHandler{
	
	public RoleBasedAuthenticationSuccessHandler() {
		//通常のログイン時（元のアクセス先がない場合）の遷移先
		setDefaultTargetUrl("/");
	}
	
	
		//※１　private final RequestCache requestCache;
		
		/*※１
		@Override
		public void onAuthenticationSuccess(
				HttpServletRequest request,
				HttpServletResponse response,
				Authentication authentication)
				throws IOException, ServletException {
			
			//全ユーザー共通のメニュー画面へ遷移
			response.sendRedirect(request.getContextPath() + "/");
		}
		*/
}

			/*
			// ログイン前のアクセス先を取得
			SavedRequest savedRequest =
						requestCache.getRequest(request, response);
			
			boolean isPaymentRequest = false;
			boolean isStoresRequest = false;
			
			if (savedRequest != null) {
				String path = URI.create(
							savedRequest.getRedirectUrl()
				).getPath();
			
			
			//決済画面か確認
			isPaymentRequest = 
						path.equals("/payment")
						|| path.startsWith("/payment/");
			
			//店舗管理画面化確認
			isStoresRequest =
						path.equals("/stores")
						|| path.startsWith("/stores/");
			}
			
			
			
			// 権限を確認
			boolean isAdmin = authentication.getAuthorities()
							.stream()
							.anyMatch(authority ->
										authority.getAuthority().equals("ROLE_ADMIN"));
			
			/*
			String destination = isAdmin
					? "/admin"
					: "/my-account";
					
						
			response.sendRedirect(
							request.getContextPath() + destination
					);
			*/
			
			/*
			boolean isStaffA = authentication.getAuthorities()
					.stream()
					.anyMatch(authority ->
								authority.getAuthority().equals("ROLE_STAFF_A"));
			
			String destination;
			
			if (isStoresRequest) {
				
				// 店舗管理はSTAFF_Aのみ
				if (isStaffA) {
					destination = "/stores/items";
				} 
				
				else {
					destination = "/access-denied";
				}
				
			
			} else if (isPaymentRequest) {
				destination = "/payment";
			} else if (isAdmin) {
				destination = "/admin";
			} else {
				destination = "/my-account";
			}
			
			// 保存したURLを削除
			requestCache.removeRequest(request, response);
			
			response.sendRedirect(
						request.getContextPath() + destination
			);

		}
	*/

