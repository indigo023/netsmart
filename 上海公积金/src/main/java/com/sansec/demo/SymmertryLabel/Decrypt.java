package com.sansec.demo.SymmertryLabel;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;
import java.util.Random;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class Decrypt {
	/**
	 * @param labelFlag  标签
	 * @param plainLen   原文长度
	 * @param rsaMode    rsa加解密的模式
	 * @throws KeyStoreException 
	 * @throws NoSuchProviderException  该异常为找不到传入的提供者
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws CertificateException     证书异常
	 * @throws IOException 
	 * @throws UnrecoverableEntryException
	 * @throws NoSuchPaddingException  该异常为没有这种填充模式
	 * @throws InvalidKeyException     该异常为传入的key无效
	 * @throws InvalidAlgorithmParameterException 该异常通常为安装的jdk中jre的以来有问题、没有ssl支持的相关证书包 
	 * @throws IllegalBlockSizeException  该异常为非法锁定大小的异常
	 * @throws BadPaddingException 该异常通常为算法使用的Provider不一致
	 */
	public static void decrypt(String labelFlag, int plainLen, String Mode,byte[] tTemp) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableEntryException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException  {
		//声明一个密钥库对象
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);
		 
		//生成解密密钥
		SwLabelKeyStore.SecretKeyEntry Key = (SwLabelKeyStore.SecretKeyEntry) keyStore.getEntry(labelFlag, null);
		SecretKey secretKey = Key.getSecretKey();
		//声明原文
		byte[] plain = new byte[plainLen];
		
		byte[] iv = null;
		
		//根据不同mode值进行判断，从而执行相应操作
		
		//当模式为AES/CBC时 iv的 值为16位的数组
		if (Mode.contains("AES/CBC")) {
			iv = new byte[16];
			new Random().nextBytes(iv);
		} 
		//当模式为DESede/CBC时 iv的 值为8位的数组
		else if (Mode.contains("DESede/CBC")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		} 
		//当模式为3DES/CBC时 iv的 值为8位的数组
		else if (Mode.contains("3DES/CBC")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		}
		
		//实例化解密对象
		Cipher cipher = Cipher.getInstance(Mode, "SwxaJCE");
		if (iv != null) {
			cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
		} else {
			cipher.init(Cipher.DECRYPT_MODE, secretKey);
		}
		//声明一个数组 用于接收解密后的数据
		byte[] tResult = cipher.doFinal(tTemp);
		
	}
	
		
	}
