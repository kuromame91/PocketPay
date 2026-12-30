package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.ChargeRequestStatus;
import com.example.demo.model.Wallet;
import com.example.demo.model.WalletRepository;
import com.example.demo.service.ChargeRequestService;
import com.example.demo.service.UserService;
import com.example.demo.service.WalletService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/my-account/charge-request")
@RequiredArgsConstructor
public class ChargeRequestController {
    private final ChargeRequestService chargeRequestService;
    private final WalletRepository walletRepository;

    // チャージ依頼処理
    @PostMapping
    public String requestCharge(
            @RequestParam BigDecimal amount,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            chargeRequestService.requestCharge(
                    authentication.getName(),
                    amount
            );

            redirectAttributes.addFlashAttribute(
                    "chargeMessage",
                    "チャージ依頼を送信しました。管理者の確認をお待ちください。"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/my-account";
    }
}
