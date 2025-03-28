package com.sansec.demo.PBKDF2;

import javax.crypto.SecretKey;
import javax.xml.bind.DatatypeConverter;

import com.sansec.devicev4.util.BytesUtil;


/** 
 * 算法支持："PBKDF2WithHmacSHA224"/"PBKDF2WithHmacSHA256"/"PBKDF2WithHmacSHA384"/"PBKDF2WithHmacSHA512"
 */

public class PBKDF2Test {

	public static void main(String[] args) throws Exception {
		//声明算法，此处以PBKDF2WithHmacSHA1 为例
		String alg="PBKDF2WithHmacSHA1";

		// 生成密钥 
		SecretKey key = GetPBKDF2.getPBKDF2("pass\0word", "sa\0lt",alg);

		//返回其主编码格式的键
		byte[] hash = key.getEncoded();

		//将byte数组转换为16进制的字符串
		System.out.println(DatatypeConverter.printHexBinary(hash));

		//声明原文
		byte[] palin = new byte[128];
		System.out.println("原始数据: " + BytesUtil.bytes2hex(palin));

		// 进行加密解密操作
		DoEncDec. doEncDec(key,"AES/ECB/NOPADDING",palin);
	}
}
