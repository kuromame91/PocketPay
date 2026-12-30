package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Item;
import com.example.demo.service.ItemService;

import lombok.RequiredArgsConstructor;

//HTTPリクエストを受け取る・Viewを返す
@Controller
@RequestMapping("/stores")
@RequiredArgsConstructor
public class StoreController {
	
	private final ItemService itemService;
	
	//商品一覧画面
	@GetMapping
	public String showItems(Model model) {
		
		model.addAttribute("items", itemService.findAllItems());
		
		return "stores/items";
	}
	
	//商品登録画面
	@GetMapping("/items/new")
	public String showRegisterForm(Model model) {
		
		model.addAttribute("item", new Item());
		
		return "stores/item-form";
	}
	
	//商品登録処理
	@PostMapping("/items")
	public String registerItem(
				@ModelAttribute Item item,
				Model model,
				RedirectAttributes redirectAttributes) {
		
		try {
				itemService.registerItem(item);
				
				redirectAttributes.addFlashAttribute(
							"successMessage", "商品を登録しましした。"
				);
				
				return "redirect:/stores";
			
		} catch (IllegalArgumentException e) {
			model.addAttribute("errorMessage", e.getMessage());
			
			return "stores/item-form";
		}
		
	}
	
	//商品変更画面の表示
	@GetMapping("/items/{id}/edit")
	public String showEditForm(
				@PathVariable Long id,
				Model model) {
			
			Item item = itemService.findItemById(id);
			model.addAttribute("item", item);

			return "stores/item-form";
		
	}
	
	//商品情報の更新
	@PostMapping("/items/{id}")
	public String updateItem(
			@PathVariable Long id,
			@ModelAttribute Item item,
			Model model,
			RedirectAttributes redirectAttributes) {
	
		try {
				itemService.updateItem(id, item);
				redirectAttributes.addFlashAttribute(
						"successMessage", "商品情報を更新しました。");
			return "redirect:/stores";
			
		} catch (IllegalArgumentException e) {
			item.setId(id);
			model.addAttribute("item", item);
			model.addAttribute("errorMessage", e.getMessage());
			
			return "stores/item-form";
		}

	}
	
	//商品削除
	@PostMapping("/items/{id}/delete")
	public String deleteItem(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {
		Item item = itemService.findItemById(id);
		itemService.delete(item);
		
		redirectAttributes.addFlashAttribute(
				"successMessage", "商品を削除しました。");
		
		return "redirect:/stores";
	}
	
}
