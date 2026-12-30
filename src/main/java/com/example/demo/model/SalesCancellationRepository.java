package com.example.demo.model;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesCancellationRepository extends JpaRepository<SalesCancellation, Long>{
	
	boolean existsByOriginalOrderId(String originalOrderId);
	
	//取消番号から取消履歴を取得
	Optional<SalesCancellation> findByCancellationId(
			String cancellationId);

}
