package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
		name = "salescancellations",
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_cancellation_purchase_order",
						columnNames = "purchase_order_id"
				),
				@UniqueConstraint(
						name = "uk_cancellation_original_order",
						columnNames = "original_order_id"
				),
				@UniqueConstraint(
						name = "uk_cancellation_id",
						columnNames = "cancellation_id"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor

public class SalesCancellation {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//取消番号
	@Column(name = "cancellation_id", nullable = false, length = 50)
	private String cancellationId;
	
	//元の注文番号
	@Column(name = "original_order_id", nullable = false, length = 50)
	private String originalOrderId;
	
	//元の注文
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "purchase_order_id", nullable = false)
	private PurchaseOrder purchaseOrder;
	
	//購入者
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	
	@Column(name = "user_name", length = 100)
	private String userName;
	
	//取消金額
	@Column(name = "total_amount", nullable = false, precision = 10, scale = 0)
	private BigDecimal totalAmount;
	
	//取消日時
	@Column(name = "canceled_at", nullable = false)
	private LocalDateTime canceledAt;

	
}
