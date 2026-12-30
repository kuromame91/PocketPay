package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)

//注文全体の管理
public class PurchaseOrder {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//QRコードに含まれる、推測混雑ななランダム文字列
	@Column(nullable = false, unique = true, length = 64)
	private String token;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status;
	
	@Column(nullable = false, precision = 15, scale = 0)
	private  BigDecimal totalAmount;
	
	@Column(nullable = false)
	private LocalDateTime expiresAt;
	
	@OneToMany(mappedBy = "purchaseOrder",
					cascade = CascadeType.ALL,
					orphanRemoval = true)
	private List<PurchaseOrderDetail> details = new ArrayList<>();
	
	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime createdDate;
	
	@LastModifiedDate
	private LocalDateTime updatedDate;
	
	//決済完了日時
	private LocalDateTime paidAt;

	public void addDetail(PurchaseOrderDetail detail) {
				detail.setPurchaseOrder(this);
				details.add(detail);
	}
}
