package com.example.demo.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;


import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

//アプリケーションの処理・ビジネスロジック
@Service
public class QrCodeService {
	
	public String createPngBase64(String text) {
		
		try {
				BitMatrix matrix = new QRCodeWriter().encode(
						text,
						BarcodeFormat.QR_CODE,
						320,
						320
			 );
				
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			
			MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
			
			return Base64.getEncoder().encodeToString(outputStream.toByteArray());
		} catch (WriterException | IOException e) {
			throw new IllegalStateException(
					"QRコードの生成に失敗しました。", e
			);
		  }
  	}

}
