package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.ChargeRequestStatus;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ChargeRequestService {
	private final WalletRepository walletRepository;

    // DECIMAL(15,0)の最大値
    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("999999999999999");

    /**
     * USER：チャージ依頼
     */
    @Transactional
    public void requestCharge(String loginId, BigDecimal amount) {

        // ① 金額チェック
        validateAmount(amount);

        // ② Walletをロックして取得
        Wallet wallet = walletRepository
                .findByLoginIdForUpdate(loginId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "ウォレットが見つかりません。"));

        // ③ 未対応の依頼が存在するか確認
        if (wallet.getChargeRequestStatus()
                == ChargeRequestStatus.PENDING) {

            throw new IllegalStateException(
                    "すでにチャージ依頼があります。");
        }

        // ④ チャージ依頼を登録
        wallet.setChargeRequestAmount(amount);
        wallet.setChargeRequestStatus(
                ChargeRequestStatus.PENDING);
        wallet.setChargeRequestedAt(LocalDateTime.now());
    }

    /**
     * ADMIN：未対応のチャージ依頼一覧
     */
    @Transactional(readOnly = true)
    public List<Wallet> findPendingRequests() {

        return walletRepository.findChargeRequests(
                ChargeRequestStatus.PENDING);
    }

    /**
     * ADMIN：チャージ承認
     */
    @Transactional
    public void approveCharge(Long userId) {

        // ① Walletをロック
        Wallet wallet = findPendingWallet(userId);

        // ② 依頼金額を確認
        BigDecimal amount = wallet.getChargeRequestAmount();

        validateAmount(amount);

        // ③ 残高の上限確認
        BigDecimal newBalance = wallet.getBalance().add(amount);

        if (newBalance.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalStateException(
                    "残高の上限を超えています。");
        }

        // ④ 残高を加算
        wallet.setBalance(newBalance);

        // ⑤ 依頼状態を承認済みに変更
        wallet.setChargeRequestStatus(
                ChargeRequestStatus.APPROVED);
    }

    /**
     * ADMIN：チャージ却下
     */
    @Transactional
    public void rejectCharge(Long userId) {

        // ① Walletをロック
        Wallet wallet = findPendingWallet(userId);

        // ② 依頼状態を却下に変更
        wallet.setChargeRequestStatus(
                ChargeRequestStatus.REJECTED);
    }

    /**
     * 承認待ちのWalletをロックして取得
     */
    private Wallet findPendingWallet(Long userId) {

        Wallet wallet = walletRepository
                .findLockedByMemberId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "ウォレットが見つかりません。"));

        if (wallet.getChargeRequestStatus()
                != ChargeRequestStatus.PENDING) {

            throw new IllegalStateException(
                    "承認待ちのチャージ依頼がありません。");
        }

        return wallet;
    }

    /**
     * チャージ金額のチェック
     */
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "チャージ金額は1円以上を指定してください。");
        }

        if (amount.stripTrailingZeros().scale() > 0
                || amount.compareTo(MAX_AMOUNT) > 0) {

            throw new IllegalArgumentException(
                    "チャージ金額が不正です。");
        }
    }
}
