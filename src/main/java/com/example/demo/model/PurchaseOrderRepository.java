package com.example.demo.model;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;


//DBとのやりとり 自分でSQLを書かなくても、findById()などが使えるようになる
//extends JpaRepository<Member, Long>で findAll()など利用できる
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long>{
	
	
	Optional<PurchaseOrder> findByToken(String token);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT o FROM PurchaseOrder o
			WHERE o.token =:token
	""")
	Optional<PurchaseOrder> findByTokenForUpdate(
				@Param("token") String token
	);
	
	@Query("""
			SELECT DISTINCT o FROM PurchaseOrder o
			LEFT JOIN FETCH o.details
			WHERE o.token = :token
	""")
	Optional<PurchaseOrder> findByTokenWithDetails(
				@Param("token") String token
	);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT o FROM PurchaseOrder o
			WHERE o.id = :id
	""")
	Optional<PurchaseOrder> findByIdForUpdate(
				@Param("id") Long id
	);

}
