package com.example.demo.model;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

//DBとのやりとり 自分でSQLを書かなくても、findById()などが使えるようになる
//extends JpaRepository<Member, Long>で findAll()など利用できる
public interface WalletRepository extends JpaRepository<Wallet, Long>{
	
	//ログインIDからWalletを検索
	Optional<Wallet> findByUser_LoginId(String loginId);
	
	//UserのDB上のIDからWalletを検索
	Optional<Wallet> findByUser_Id(Long id);
	
	
	//ログインIDからwalletをロックして取得
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT w FROM Wallet w
			WHERE w.user.loginId = :loginId
	""")
	
	Optional<Wallet> findByLoginIdForUpdate(
			@Param("loginId") String loginId);
	
	//更新時にWalletをロックして取得（会員ID）
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT w FROM Wallet w
			WHERE w.user.id = :userId
	""")
	Optional<Wallet> findLockedByMemberId(
			@Param("userId") Long userId);
	
	// ADMIN向け：チャージ依頼一覧
    @Query("""
        SELECT w FROM Wallet w
        JOIN FETCH w.user
        WHERE w.chargeRequestStatus = :status
        ORDER BY w.chargeRequestedAt ASC
    """)
    List<Wallet> findChargeRequests(
            @Param("status") ChargeRequestStatus status
    );

}
