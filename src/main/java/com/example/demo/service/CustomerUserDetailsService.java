package com.example.demo.service;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.model.UserRepository;
import com.example.demo.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class CustomerUserDetailsService implements UserDetailsService{
	
	//Repositoryを受け取る
	private final UserRepository userRepository;
	
	@Override
	public UserDetails loadUserByUsername(String loginId)
				throws UsernameNotFoundException{
		
		com.example.demo.model.User account =
				userRepository.findByLoginId(loginId)
				.orElseThrow(() ->
					new UsernameNotFoundException("会員が見つかりません")
						);
		
		return new CustomUserDetails(
					account.getId(),
					account.getLoginId(),
					account.getPassword(),
					account.getRole(),
					org.springframework.security.core.userdetails.User
						.withUsername(account.getLoginId())
						.password(account.getPassword())
						.roles(account.getRole())
						.build()
						.getAuthorities()
					
		);
}

	/**
	@Override
	public UserDetails loadUserByUsername(String loginId)
				throws UsernameNotFoundException{
		
		com.example.demo.model.User account =
				userRepository.findByLoginId(loginId)
				.orElseThrow(() ->
					new UsernameNotFoundException("会員が見つかりません")
						);
		
		return org.springframework.security.core.userdetails.User
					.withUsername(account.getLoginId())
					.password(account.getPassword())
					.roles(account.getRole())
					.build();
}
**/

}
