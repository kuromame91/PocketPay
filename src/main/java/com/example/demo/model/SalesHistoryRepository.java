package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.dto.SalesDetailDto;
import com.example.demo.dto.SalesListDto;
import com.example.demo.dto.SalesSummaryDto;

//DBとのやりとり 自分でSQLを書かなくても、findById()などが使えるようになる
//extends JpaRepository<Member, Long>で findAll()など利用できる
public interface SalesHistoryRepository extends JpaRepository<SalesHistory, Long>{
	
	
	//注文番号から販売履歴を検索
	List<SalesHistory> findByOrderId(String orderId);
	
	//ユーザーIDから購入履歴を検索（新しい順）
	List<SalesHistory> findByUser_IdOrderByCreatedDateDesc(Long userId);
	
	//注文番号と決済状態から検索
	List<SalesHistory> findByOrderIdAndStatus(
			String orderId,
			Integer status
	);
	
	//販売完了した商品の売上合計
	@Query("""
			SELECT COALESCE(SUM(s.amount * s.quantity), 0)
			FROM SalesHistory s
			WHERE s.status = :status
			""")
	BigDecimal calculateTotalSales(@Param("status") Integer status);
	
	//★このクエリは改善が必要かも
	@Query("""
			SELECT new com.example.demo.dto.SalesSummaryDto(
				s.orderId,
				MAX(s.paidAt),
				MAX(s.userName),
				MAX(s.user.id),
				SUM(s.amount * s.quantity),
				MAX(s.status)
			)
			FROM SalesHistory s
			WHERE
					s.paidAt >= :startDate
					AND s.paidAt < :endDate
					AND (
						:role = 'ADMIN'
						OR s.user.id = :userId
						OR (
							:role = 'STAFF'
							AND s.user.role = 'USER'
						)
					)
			GROUP BY
				s.orderId
			ORDER BY MAX(s.paidAt) DESC
			""")
		List<SalesSummaryDto> findSalesSummary(
					@Param("userId") Long userId,
					@Param("role") String role,
					@Param("startDate") LocalDateTime startDate,
					@Param("endDate") LocalDateTime endDate
		);
	
	@Query("""
			SELECT COALESCE(SUM(s.amount * s.quantity), 0)
			FROM SalesHistory s
			WHERE
					s.status = 1
					AND s.paidAt >= :startDate
					AND s.paidAt < :endDate
					AND (
							:role = 'ADMIN'
							OR s.user.id = :userId
							OR (
									:role = 'STAFF'
									AND s.user.role = 'USER'
							)
					)
			""")
	
	BigDecimal calculateTotalSales(
			@Param("userId") Long userId,
			@Param("role") String role,
			@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate
	);
	
	@Query("""
			SELECT COUNT(DISTINCT s.orderId)
			FROM SalesHistory s
			WHERE 
					s.status = 1
					AND s.paidAt >= :startDate
					AND s.paidAt < :endDate
					AND (
							:role = 'ADMIN'
							OR s.user.id = :userId
							OR (
									:role = 'STAFF'
									AND s.user.role = 'USER'
							)
					)
			""")
	
	Long countCompletedOrders(
			@Param("userId") Long userId,
			@Param("role") String role,
			@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate
	);
	
	
	@Query("""
			SELECT new com.example.demo.dto.SalesDetailDto(
				s.orderId,
				s.paidAt,
				s.userName,
				s.jan,
				s.name,
				s.quantity,
				s.amount,
				s.tax,
				s.amount * s.quantity,
				s.status
			)
			FROM SalesHistory s
			WHERE
					s.orderId = :orderId
					AND (
						:role = 'ADMIN'
						OR s.user.id = :userId
						OR (
							:role = 'STAFF'
							AND s.user.role = 'USER'
						)
					)
			ORDER BY s.id DESC
			""")
		List<SalesDetailDto> findSalesDetails(
					@Param("orderId") String orderId,
					@Param("userId") Long userId,
					@Param("role") String role

		);
		
		//取消対象の履歴取得
		List<SalesHistory> findByOrderIdOrderByIdAsc(String orderid);
		
		@Query("""
			    SELECT new com.example.demo.dto.SalesListDto(
			        s.orderId,
			        s.orderId,
			        MAX(s.paidAt),
			        MAX(s.userName),
			        MAX(s.user.id),
			        SUM(s.amount * s.quantity),
			        MAX(s.status),
			        'ORDER'
			    )
			    FROM SalesHistory s
			    WHERE
			        (
			            (s.paidAt >= :startDate AND s.paidAt < :endDate)
			            OR EXISTS (
			                SELECT c.id
			                FROM SalesCancellation c
			                WHERE c.originalOrderId = s.orderId
			                  AND c.canceledAt >= :startDate
			                  AND c.canceledAt < :endDate
			            )
			        )
			        AND (
			            :role = 'ADMIN'
			            OR s.user.id = :userId
			            OR (:role = 'STAFF' AND s.user.role = 'USER')
			        )
			    GROUP BY s.orderId
			    ORDER BY MAX(s.paidAt) DESC
			    """)
			List<SalesListDto> findOrderRowsForSalesList(
			        @Param("userId") Long userId,
			        @Param("role") String role,
			        @Param("startDate") LocalDateTime startDate,
			        @Param("endDate") LocalDateTime endDate
			);
		
		@Query("""
			    SELECT new com.example.demo.dto.SalesListDto(
			        c.cancellationId,
			        c.originalOrderId,
			        c.canceledAt,
			        c.userName,
			        c.user.id,
			        c.totalAmount,
			        2,
			        'CANCELLATION'
			    )
			    FROM SalesCancellation c
			    WHERE
			        c.canceledAt >= :startDate
			        AND c.canceledAt < :endDate
			        AND (
			            :role = 'ADMIN'
			            OR c.user.id = :userId
			            OR (:role = 'STAFF' AND c.user.role = 'USER')
			        )
			    ORDER BY c.canceledAt DESC
			    """)
			List<SalesListDto> findCancellationRowsForSalesList(
			        @Param("userId") Long userId,
			        @Param("role") String role,
			        @Param("startDate") LocalDateTime startDate,
			        @Param("endDate") LocalDateTime endDate
			);
}
