package com.sansec.demo.RSA;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

//RSA加密
public class Encrypt {
	/**
	 * @param publickey  用于加密运算的公钥对象
	 * @param plain      原文
	 * @param transformation RSA算法加解密的模式
	 * @return  返回一个Byte类型的数组用于存放加密后的数据
	 * @throws InvalidKeyException 该异常为传入的key无效
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的解密算法
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 * @throws NoSuchPaddingException 该异常为没有这种填充模式
	 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
	 * @throws BadPaddingException  该异常为算法使用的Provider不一样
	 */
	public static byte[] encrypt(PublicKey publickey,byte[] plain,String transformation) throws NoSuchAlgorithmException, NoSuchProviderException,
	NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException {

		// 用于指明加密模式和提供者的名称
		Cipher cipher = Cipher.getInstance(transformation, "SwxaJCE");

		////初始化Cipher对象 进行公钥加密
		cipher.init(Cipher.ENCRYPT_MODE, publickey);

		// 加密 传进原文
		byte[] tTemp = cipher.doFinal(plain);

		//返回加密结果
		return tTemp;
	}

}