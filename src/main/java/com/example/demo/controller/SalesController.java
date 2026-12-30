package com.example.demo.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.SalesDetailDto;
import com.example.demo.dto.SalesSummaryDto;
import com.example.demo.model.SalesCancellation;
import com.example.demo.dto.SalesListDto;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.CancellationService;
import com.example.demo.service.SalesService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/sales")

//ログインユーザの情報を取得する
public class SalesController {
	
	private final SalesService salesService;
	private final CancellationService cancellationService;
	
	@GetMapping
	public String showSales(
				Authentication authentication,
				@RequestParam(required = false)
				@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
				LocalDate startDate,
				
				@RequestParam(required = false)
				@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
				LocalDate endDate,
				
				Model model) {
		
		//デフォルト表示は当日
		LocalDate today = LocalDate.now();
		
		if (startDate == null) {
			startDate = today;
		}
		
		if (endDate == null) {
			endDate = today;
		}
		
		model.addAttribute("startDate", startDate);
		model.addAttribute("endDate", endDate);
		
		//期間の入力チェック
		if (startDate.isAfter(endDate)) {
			model.addAttribute(
						"dateError",
						"開始日は終了日以前の日付を指定してください。");
			
			model.addAttribute("salesList", List.of());
			model.addAttribute("totalSales", BigDecimal.ZERO);
			model.addAttribute("orderCount", 0L);
			
			return "sales/list";
			
		}
		
		CustomUserDetails userDetails =
				(CustomUserDetails) authentication.getPrincipal();
		
		Long userId = userDetails.getUserId();
		String role = userDetails.getRole();
		
		//開始日は午前0時
		LocalDateTime startDateTime =
						startDate.atStartOfDay();
		
		//終了日は翌日午前0時（この日時は含めない）
		LocalDateTime endDateTime =
				endDate.plusDays(1).atStartOfDay();
		
		//売上一覧
		List<SalesListDto> salesList =
					salesService.findSalesList(
							userId, role, startDateTime, endDateTime);
		
		model.addAttribute(
				"canCancel",
				"ADMIN".equals(role) || "STAFF".equals(role));
		
		
		//売上総額
		BigDecimal totalSales =
				salesService.calculateTotalSales(
						userId, role, startDateTime, endDateTime);
		
		//決済件数
		Long orderCount =
				salesService.countCompletedOrders(
						userId, role, startDateTime, endDateTime);
		
		model.addAttribute("salesList", salesList);
		model.addAttribute("totalSales", totalSales);
		model.addAttribute("orderCount", orderCount);
		
		
		return "sales/list";
	}
	
	@GetMapping("/detail/{orderId}")
	public String showSalesDetail(
				@PathVariable String orderId,
				Authentication authentication,
				Model model) {
		
		CustomUserDetails userDetails =
				(CustomUserDetails) authentication.getPrincipal();
		
		Long userId = userDetails.getUserId();
		String role = userDetails.getRole();
		
		List<SalesDetailDto> details =
					salesService.findSalesDetails(
							orderId, userId, role);
		
		//決済が存在しない、または閲覧期限がない場合
		if(details.isEmpty()) {
			return "redirect:/sales?error=notfound";
		}
		
		model.addAttribute("details", details);
		model.addAttribute("order", details.get(0));
		
		return "sales/detail";
	}
	
	@PostMapping("/cancel/{orderId}")
	public String cancelSales(
	        @PathVariable String orderId,
	        Authentication authentication,
	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate startDate,
	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate endDate,
	        RedirectAttributes redirectAttributes) {

	    CustomUserDetails userDetails =
	            (CustomUserDetails) authentication.getPrincipal();

	    Long userId = userDetails.getUserId();
	    String role = userDetails.getRole();

	    try {
	        cancellationService.cancel(orderId, userId, role);

	        redirectAttributes.addFlashAttribute(
	                "successMessage",
	                "注文を取り消しました。"
	        );

	    } catch (AccessDeniedException e) {

	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "この注文を取り消す権限がありません。"
	        );

	    } catch (IllegalArgumentException | IllegalStateException e) {

	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                e.getMessage()
	        );
	    }

	    // 検索期間を維持する
	    if (startDate != null) {
	        redirectAttributes.addAttribute(
	                "startDate",
	                startDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
	        );
	    }

	    if (endDate != null) {
	        redirectAttributes.addAttribute(
	                "endDate",
	                endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
	        );
	    }

	    return "redirect:/sales";
	}
	
	@GetMapping("/cancellation/{cancellationId}")
	public String showCancellationDetail(
	        @PathVariable String cancellationId,
	        Authentication authentication,
	        Model model,
	        RedirectAttributes redirectAttributes) {

	    CustomUserDetails userDetails =
	            (CustomUserDetails) authentication.getPrincipal();

	    Long userId = userDetails.getUserId();
	    String role = userDetails.getRole();

	    try {

	        // ① 取消履歴を取得（閲覧権限も確認）
	        SalesCancellation cancellation =
	                cancellationService.findCancellationDetail(
	                        cancellationId, userId, role);

	        // ② 元注文の商品明細を取得
	        List<SalesDetailDto> details =
	                salesService.findSalesDetails(
	                        cancellation.getOriginalOrderId(),
	                        userId,
	                        role);

	        if (details.isEmpty()) {
	            redirectAttributes.addFlashAttribute(
	                    "errorMessage",
	                    "取消対象の商品明細が見つかりません。");
	            return "redirect:/sales";
	        }

	        // ③ Modelに設定
	        model.addAttribute("cancellation", cancellation);
	        model.addAttribute("originalOrder", details.get(0));
	        model.addAttribute("details", details);
	        model.addAttribute(
	                "totalAmount",
	                cancellation.getTotalAmount());

	        return "sales/cancellation-detail";

	    } catch (AccessDeniedException  e) {

	        redirectAttributes.addFlashAttribute(
	                "errorMessage", "この取消履歴を閲覧する権限がありません。");

	        return "redirect:/sales";
	        
	    } catch (IllegalArgumentException e) {

	        redirectAttributes.addFlashAttribute(
	                "errorMessage", e.getMessage());

	        return "redirect:/sales";
	    }
	}
	
}
