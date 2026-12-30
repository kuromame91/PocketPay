package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;

import com.example.demo.security.RoleBasedAuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {
	
	/*
	@Bean
	public RequestCache requestCache() {
		return new HttpSessionRequestCache();
	}
	*/
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	
	@Bean
	public SecurityFilterChain securityFilterChain(
				HttpSecurity http,
				RoleBasedAuthenticationSuccessHandler successHandler) throws Exception {
		
		http

				.authorizeHttpRequests(auth -> auth
						
						//ログイン不要
						.requestMatchers(
								"/", "/login", "/users/new", "/users",
								"/css/**", "/js/**"
								).permitAll()
						
						//ADMINのみ
						.requestMatchers("/admin", "/admin/**")
								.hasRole("ADMIN")
								
						// 直接チャージできるのはADMIN・STAFF
						.requestMatchers(HttpMethod.POST, "/my-account/charge")
								.hasAnyRole("ADMIN", "STAFF")

						// チャージ依頼はUSERのみ
						.requestMatchers(HttpMethod.POST, "/my-account/charge-request")
								.hasRole("USER")
								
						.requestMatchers("/my-account", "/my-account/**")
								.hasAnyRole("STAFF", "USER")
						
						.requestMatchers("/stores", "/stores/**")
								.hasAnyRole("ADMIN", "STAFF", "USER")
						
						.requestMatchers("/payment", "/payment/**")
								.hasAnyRole("ADMIN", "STAFF", "USER")
								
						.requestMatchers("/purchase", "/purchase/**")
								.hasAnyRole("ADMIN", "STAFF", "USER")
						
								
						.requestMatchers(HttpMethod.POST, "/sales/cancel/**")
						.hasAnyRole("ADMIN", "STAFF")
						
						.requestMatchers("/sales/**")
						.hasAnyRole("ADMIN", "STAFF", "USER")
						
						//その他はログイン必須
						.anyRequest().authenticated()		
						
				)
				.formLogin(form -> form
						//ログイン画面を表示するURL　controllerの@GetMapping("/login")が呼ばれる
						.loginPage("/login")
						//ログイン認証(POST)を受け付けるURLの指定。HTMLの<form ・・・ method="post">
						.loginProcessingUrl("/login")
						.usernameParameter("loginId")
						.passwordParameter("password")
						//ログインに成功したあとの処理(roleごとに遷移先を変えるなど)
						.successHandler(successHandler)
						.failureUrl("/login?error")
						//ログイン前でもTOP画面や会員登録画面を表示できるようにする
						.permitAll()
				)
				.logout(logout -> logout
						.logoutSuccessUrl("/")
						.permitAll()
				);
				
			return http.build();

	}
}
