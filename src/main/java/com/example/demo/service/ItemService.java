package com.example.demo.service;


import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Item;
import com.example.demo.model.ItemRepository;

import lombok.RequiredArgsConstructor;

//アプリケーションの処理・ビジネスロジック
@Service
@RequiredArgsConstructor
public class ItemService {
	
	//Repositoryを受け取る
	private final ItemRepository itemRepository;
	
	//商品一覧
	@Transactional(readOnly = true)
	public List<Item> findAllItems(){
		return itemRepository.findAll();
	}
	
	//商品IDから検索
	@Transactional(readOnly = true)
	public Item findItemById(Long id) {
		return itemRepository.findById(id)
				   .orElseThrow(() ->
				   			new IllegalArgumentException("商品がみつかりません。ID：" + id)
						   );
	}
	
	//商品登録
	@Transactional
	public Item registerItem(Item item) {
		
		//JANコードの重複確認
		if (itemRepository.existsByJan(item.getJan())) {
			throw new IllegalArgumentException("このJANコードはすでに登録されています。");
		}
				
		validateItem(item);
		
		return itemRepository.save(item);
	}
	
	
	//商品情報更新
	@Transactional
	public Item updateItem(Long id, Item updatedItem) {
		
		//更新対象の商品を取得
		Item item = findItemById(id);
		
		//別の商品とJANコードが重複していないか確認
		itemRepository.findByJan(updatedItem.getJan())
					.filter(existingItem -> !existingItem.getId().equals(id))
					.ifPresent(existingItem -> {
						throw new IllegalArgumentException(
									"このJANコードは既に登録されています。"
						);
					});
		
	validateItem(updatedItem);
	
	//更新対象の商品に新しい情報を設定
	item.setJan(updatedItem.getJan());
	item.setName(updatedItem.getName());
	item.setAmount(updatedItem.getAmount());
	item.setTax(updatedItem.getTax());
	item.setStock(updatedItem.getStock());
	
	return itemRepository.save(item);
	}
	
	@Transactional
	public void delete(Item item) {
			itemRepository.delete(item);
	}
	
	//購入可能な商品一覧
	@Transactional(readOnly = true)
	public List<Item> findAvailableItems(){
		return itemRepository.findByStockGreaterThanOrderByNameAsc(0);
	}
	
	//商品情報の入力チェック
	private void validateItem(Item item) {
		
		if(item.getJan() == null || item.getJan().isBlank()) {
			throw new IllegalArgumentException("JANコードを入力してください。");
		}
	
	
	if(item.getName() == null || item.getName().isBlank()) {
		throw new IllegalArgumentException("商品名を入力してください。");
		}
	
	if (item.getAmount() == null
	        || item.getAmount().compareTo(BigDecimal.ZERO) < 0
	        || item.getAmount().stripTrailingZeros().scale() > 0) {
	    throw new IllegalArgumentException(
	            "商品価格は0円以上の整数で入力してください。"
	    				);
		}
	
	if(item.getTax() == null || item.getTax() < 0 || item.getTax() > 100) {
		throw new IllegalArgumentException("税率は0～100で入力してください。");
		}
	
	if(item.getStock() == null || item.getStock() < 0) {
		throw new IllegalArgumentException("在庫数は0以上で入力してください。");
		}	
	}
	

}
