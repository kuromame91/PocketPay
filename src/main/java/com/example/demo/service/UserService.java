package com.example.demo.service;

import java.math.BigDecimal;
import java.util.List;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AdminUserWalletSummary;
import com.example.demo.dto.UserSummary;
import com.example.demo.model.User;
import com.example.demo.model.UserRepository;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;


import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class UserService {
	
	//Repositoryを受け取る
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final WalletRepository walletRepository;
	
	//USER権限の会員一覧
	public List<UserSummary> findUsersByRole(String role) {
		return userRepository.findByRole(role)
					.stream()
					.map(user -> new UserSummary(
								user.getId(),
								user.getLoginId(),
								user.getName()
							))
							.toList();
	}
	
	//ログイン中の会員情報を取得
	public UserSummary findSummaryByLoginId(String loginId) {
		User user = findUserByLoginId(loginId);

		return new UserSummary(
					user.getId(),
					user.getLoginId(),
					user.getName()
				);
	}
	
	//会員の名前を変更
	
	@Transactional
	public void updateName(String loginId, String name) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException(
					"名前を入力してください。"
					);
		}
		
		User user = findUserByLoginId(loginId);
		user.setName(name.trim());
		
		userRepository.save(user);
	}
	
	//パスワードを変更
	@Transactional
	public void changePassword(
				String loginId,
				String currentPassword,
				String newPassword,
				String confirmPassword) {
		
		if (newPassword == null || newPassword.length() < 8) {
			throw new IllegalArgumentException(
						"新しいパスワードは8文字以上にしてください。"
					);
		}
		
		if(!newPassword.equals(confirmPassword)) {
				throw new IllegalArgumentException(
							"新しいパスワードと確認用パスワードが一致しません。"
						);
		}
	
	
	User user = findUserByLoginId(loginId);
	
	//現在のパスワードを確認
	
	if(!passwordEncoder.matches(
			currentPassword, user.getPassword())) {
		throw new IllegalArgumentException(
				"現在のパスワードが正しくありません。"
		);
	}
	
	// 新しいパスワードをハッシュ化して保存
	user.setPassword(passwordEncoder.encode(newPassword));
	
	userRepository.save(user);
	}
	
	private User findUserByLoginId(String loginId) {
		return userRepository.findByLoginId(loginId)
						.orElseThrow(() -> 
									new IllegalArgumentException(
												"会員情報が見つかりません。"
									));
	}
	
	@Transactional
	public void register(
			String loginId,
			String name,
			String rawPassword) {
	
	if (userRepository.existsByLoginId(loginId)) {
		throw new IllegalArgumentException(
				"このログインIDはすでに使用されています。"
				);
	}
	
	User user = new User();
	
	user.setLoginId(loginId);
	user.setName(name);
	user.setPassword(passwordEncoder.encode(rawPassword));
	user.setRole("USER");
	
	//①会員情報を保存
	User savedUser = userRepository.save(user);
	
	//②Walletを作成
	Wallet wallet = new Wallet();
	
	wallet.setUser(savedUser);
	wallet.setBalance(BigDecimal.ZERO);
	
	//③Walletを保存
	walletRepository.save(wallet);
	
}
	
	// IDから会員情報を取得
	public UserSummary findUserById(Long id) {
		
		User user = userRepository.findById(id)
					.orElseThrow(() ->
						new IllegalArgumentException(
								"会員情報が見つかりません。"
						)
					);
		
		return new UserSummary(
					user.getId(),
					user.getLoginId(),
					user.getName()
				);
	}

	
	// 会員の名前を変更
	@Transactional
	public void updateUserName(Long id, String name) {
		
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException(
				"名前を入力してください。"	
			);
		}
		
		User user = userRepository.findById(id)
					.orElseThrow(() ->
						new IllegalArgumentException(
								"会員情報が見つかりません。"
						)
					);
		
		// 一般会員だけ変更可能
		if (!"USER".equals(user.getRole())) {
			throw new IllegalArgumentException(
					"一般会員以外は変更できません。"
			);
		}
		
		user.setName(name.trim());

		userRepository.save(user);
	}
	
	public List<AdminUserWalletSummary> findUsersWithBalance() {

	    return userRepository.findByRole("USER")
	            .stream()
	            .map(user -> {

	                Wallet wallet = walletRepository
	                        .findByUser_Id(user.getId())
	                        .orElseThrow(() ->
	                                new IllegalArgumentException(
	                                        "Walletが見つかりません。"
	                                ));

	                return new AdminUserWalletSummary(
	                        user.getId(),
	                        user.getLoginId(),
	                        user.getName(),
	                        wallet.getBalance()
	                );
	            })
	            .toList();
	}
	
	//admin権限で、名前と残高変更
	@Transactional
	public void updateUserAndBalance(
				Long id,
				String name,
				BigDecimal balance) {
		
		
		//①名前のチェック
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException(
						"名前を入力してください。"
			);
		}
		
		//②残高のチェック
		if (balance == null
				|| balance.compareTo(BigDecimal.ZERO) < 0
				|| balance.stripTrailingZeros().scale() > 0) {
			
			throw new IllegalArgumentException(
					"残高は0円以上の整数で入力してください。"
					);
		}
		
		//③会員情報を取得
		User user = userRepository.findById(id)
				.orElseThrow(() ->
					new IllegalArgumentException(
								"会員情報が見つかりません。"
						));
		//④一般会員のみ変更可能
		if (!"USER".equals(user.getRole())) {
			throw new IllegalArgumentException(
					"一般会員以外は変更できません。"
					);	
		}
		
		//⑤Walletをロックして取得
		Wallet wallet = walletRepository
				.findLockedByMemberId(id)
				.orElseThrow(() ->
							new IllegalArgumentException(
									"Walletが見つかりません。"
									));
		
		//⑥名前を変更
		user.setName(name.trim());
		
		//⑦残高を変更
		wallet.setBalance(balance);
		
		//⑧DBに保存
		userRepository.save(user);
		walletRepository.save(wallet);
	}
	
	@Transactional(readOnly = true)
	public User findByLoginId(String loginId) {

	    return userRepository.findByLoginId(loginId)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "ユーザーが見つかりません。"));
	}

}
