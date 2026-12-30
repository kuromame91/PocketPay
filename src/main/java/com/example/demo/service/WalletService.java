package com.example.demo.service;

import java.math.BigDecimal;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;


import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class WalletService {
	
	private final WalletRepository walletRepository;
	
	private static final BigDecimal MIN_CHAGE = new BigDecimal("1");
	
	private static final BigDecimal MAX_CHAGE = new BigDecimal("1000000");
	
	//ログイン会員の残高取得
	@Transactional
	public BigDecimal getBalance(String loginId) {
		
		Wallet wallet = walletRepository
				.findByLoginIdForUpdate(loginId)
				.orElseThrow(() ->
							new IllegalArgumentException(
											"Walletが見つかりません。"
									));
		return wallet.getBalance();
		
	}
	
	//チャージ（会員）
	@Transactional
	public void charge(String userId, BigDecimal amount) {
		
		//①チャージ金額チェック
		validateChargeAmount(amount);
		
		//②Walletをロックして取得
		
		Wallet wallet = walletRepository
				.findByLoginIdForUpdate(userId)
				.orElseThrow(() ->
							new IllegalArgumentException(
											"Walletが見つかりません。"
									));
		
		//③残高にチャージ金額を足す
		BigDecimal newBalance = wallet.getBalance().add(amount);
		
		wallet.setBalance(newBalance);
		
		//④保存
		walletRepository.save(wallet);
				
	}
	
	//ADMINによる残高変更
	@Transactional
	public void updateBalanceByAdmin(
					Long userId,
					BigDecimal newBalance) {
		
		if (newBalance == null 
				|| newBalance.compareTo(BigDecimal.ZERO) < 0
				|| newBalance.stripTrailingZeros().scale() > 0) {
			
			throw new IllegalArgumentException(
				"残高は0円以上の整数で入力してください。"	
			);
		}
		
		// Walletをロックして取得
		Wallet wallet = walletRepository
				.findLockedByMemberId(userId)
				.orElseThrow(() ->
							new IllegalArgumentException(
											"Walletが見つかりません。"
									));
		
		//USER以外の残高は変更させない
		if (!"USER".equals(wallet.getUser().getRole())) {
			throw new IllegalArgumentException(
					"一般会員以外の残高は変更できません。"
			);
			
		}
		
		//変更後の残高に更新
		wallet.setBalance(newBalance);
		
		walletRepository.save(wallet);
	}
	
	//チャージ金額の検証
	private void validateChargeAmount(BigDecimal amount) {
		if (amount == null 
				|| amount.compareTo(MIN_CHAGE) < 0
				|| amount.compareTo(MAX_CHAGE) > 0
				|| amount.stripTrailingZeros().scale() > 0) {
			
			throw new IllegalArgumentException(
				"チャージ金額は1円以上100万円以下の整数で入力してください。"	
			);	
		}
	}
	
	//ADMIN用のwallet残高取得
	@Transactional(readOnly = true)
	public BigDecimal getBalanceByUserId(Long userId) {
		Wallet wallet = walletRepository
				.findByUser_Id(userId)
				.orElseThrow(() ->
							new IllegalArgumentException(
											"Walletが見つかりません。"
									));
		if (!"USER".equals(wallet.getUser().getRole())) {
			throw new IllegalArgumentException(
					"一般会員以外のWalletは参照できません。"
			);
		}
		
		return wallet.getBalance();
	}
		
	

	
}
