package com.sansec.demo.RSA;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

//RSA解密
public class Decrypt {
	/**
	 * @param privatekey      用于解密的私钥对象
	 * @param encData         待解密的密文
	 * @param transformation  RSA解密所用的模式
	 * @return                解密后的结果 
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的解密算法
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 * @throws NoSuchPaddingException 该异常为没有这种填充模式
	 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
	 * @throws BadPaddingException  该异常为算法使用的Provider不一样
	 */
	public static byte[] decrypt(PrivateKey privatekey, byte[] encData,String transformation) throws InvalidKeyException, NoSuchAlgorithmException, NoSuchProviderException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {

		// 定义解密Cipher类对象
		Cipher cipher = Cipher.getInstance(transformation, "SwxaJCE");

		// 初始化Cipher类对象
		cipher.init(Cipher.DECRYPT_MODE,  privatekey);

		// 调用解密函数
		byte[] tResult = cipher.doFinal(encData);

		//返回解密结果
		return tResult;

	}
}