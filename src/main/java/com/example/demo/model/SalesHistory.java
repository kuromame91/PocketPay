package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
		name = "saleshistories",
		indexes = {
				@Index(name = "idx_sales_order_id", columnList = "order_id"),
				@Index(name = "idx_sales_user_id", columnList = "user_id")
		}
)
@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)

//決済完了後の購入履歴
public class SalesHistory {
	
	//決済状態
	public static final int STATUS_PROCESSING = 0;
	public static final int STATUS_COMPLETED = 1;
	public static final int STATUS_FAILED = -1;
	public static final int STATUS_CANCEL_COMPLETED= 2;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//注文番号
	@Column(name = "order_id", nullable = false, length = 50)
	private String orderId;
	
	//0：処理中、1：販売完了、-1：失敗確定
	@Column(nullable = false)
	private  Integer status;
	
	//購入ユーザー（users.idを参照）
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	
	//購入時点のユーザー名
	@Column(name = "user_name", length = 100)
	private String userName;
	
	//購入時点のJANコード
	@Column(length = 13)
	private String jan;
	
	//購入時点の商品名
	@Column(nullable = false, length = 100)
	private  String name;
	
	//購入時点の税込単価
	@Column(nullable = false, precision = 10, scale = 0)
	private  BigDecimal amount;
	
	//購入時点の税率
	@Column(nullable = false)
	private Integer tax;
	
	//購入数
	@Column(nullable = false)
	private Integer quantity;
	
	@CreatedDate
	@Column(name = "created_date", updatable = false)
	private LocalDateTime createdDate;
	
	@LastModifiedDate
	@Column(name = "updated_date")
	private LocalDateTime updatedDate;
	
	@Column
	private LocalDateTime paidAt;

	
}
