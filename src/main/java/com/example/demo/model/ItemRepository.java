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
public interface ItemRepository extends JpaRepository<Item, Long>{
	
	//JANコードで商品を検索
	@Query("SELECT i FROM Item i WHERE i.jan = :jan")
	Optional<Item> findByJan(String jan);
	
	//JANコードの重複確認
	boolean existsByJan(String jan);
	
	//在庫がある商品を商品名順に取得
	List<Item> findByStockGreaterThanOrderByNameAsc(Integer stock);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT i FROM Item i
			WHERE i.id = :id
	""")
	Optional<Item> findByIdForUpdate(@Param("id") Long id);
}
