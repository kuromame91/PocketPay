package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
@RequestMapping("/admin/charge-requests")
@RequiredArgsConstructor
public class ChargeRequestAdminController {
    private final ChargeRequestService chargeRequestService;
    

    @PostMapping("/{userId}/approve")
    public String approve(
            @PathVariable Long userId,
            RedirectAttributes redirectAttributes) {

        try {
            chargeRequestService.approveCharge(userId);

            redirectAttributes.addFlashAttribute(
                    "chargeMessage",
                    "チャージ依頼を承認しました。");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "chargeError",
                    e.getMessage());
        }

        return "redirect:/";
    }
    
    @PostMapping("/{userId}/reject")
    public String reject(
            @PathVariable Long userId,
            RedirectAttributes redirectAttributes) {

        try {
            chargeRequestService.rejectCharge(userId);

            redirectAttributes.addFlashAttribute(
                    "chargeMessage",
                    "チャージ依頼を却下しました。");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "chargeError",
                    e.getMessage());
        }

        return "redirect:/";
    }
}
