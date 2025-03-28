package com.sansec.demo.PBKDF2;

import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.Arrays;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

public class DoEncDec {
	/**
	 * @param key 加解密运算的key
	 * @param transformation  加解密的模式
	 * @param plain  原文
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 * @throws NoSuchPaddingException 该异常通常为没有这种填充模式
	 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
	 * @throws BadPaddingException  该异常通常为算法使用的Provider不一致
	 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
	 */
	public static void doEncDec(Key key, String transformation, byte[] plain) throws NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException  {

		
		//进行加密操作
		//实例化加密对象
		Cipher cipher = Cipher.getInstance(transformation, "SwxaJCE");

		//初始化加密对象
		cipher.init(Cipher.ENCRYPT_MODE, key);
		//声明数据接收加密运算后的数据
		byte[] tTemp = cipher.doFinal(plain);

		
		//进行解密操作
		//实例化解密后的数据
		cipher = Cipher.getInstance(transformation, "SwxaJCE");

		//初始化解密对象
		cipher.init(Cipher.DECRYPT_MODE, key);

		//声明一个byte类型的数组用于接收解密后的数据
		byte[] tResult = cipher.doFinal(tTemp);

		System.out.println("运算结果: "+ Arrays.equals(plain, tResult));
	}
}
