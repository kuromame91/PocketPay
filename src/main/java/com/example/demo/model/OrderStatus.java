package com.example.demo.model;

//classは一般的なクラス（複数のインスタンスを作られる設計図）
//enumはあらかじめ決まった列挙定数だけを持つ専用型(列挙型)
public enum OrderStatus {
	PENDING,		//決済待ち
	PAID,			//決済完了
	EXPIRED,		//QR有効期限切れ
	CANCELLED	//取消完了

}
