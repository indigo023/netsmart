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
import com.sansec.util.encoders.Hex;

public class Encrypt {
	/**
	 * @param labelFlag 标签
	 * @param plainLen  原文长度
	 * @param rsaMode   rsa的模式
	 * @return 返回一个加密后的数据
	 * @throws KeyStoreException
	 * @throws NoSuchProviderException            该异常为找不到传入的提供者
	 * @throws NoSuchAlgorithmException           该异常为找不到传入的签名算法
	 * @throws CertificateException               证书异常
	 * @throws IOException                        IO流异常
	 * @throws UnrecoverableEntryException        不可恢复的条目异常
	 * @throws NoSuchPaddingException             该异常为没有这种填充模式
	 * @throws InvalidKeyException                该异常为传入的key无效
	 * @throws InvalidAlgorithmParameterException
	 * @throws IllegalBlockSizeException          该异常为非法锁定大小的异常
	 * @throws BadPaddingException                该异常为错误的填充模式
	 */
	public static byte[] encrypt(String labelFlag, int plainLen, String Mode)
			throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException,
			IOException, UnrecoverableEntryException, NoSuchPaddingException, InvalidKeyException,
			InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {

		// 实例化密钥库对象
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		// 加载密钥库
		keyStore.load(null);

		// 生成加密的密钥
		SwLabelKeyStore.SecretKeyEntry secretKeyEntry = (SwLabelKeyStore.SecretKeyEntry) keyStore.getEntry(labelFlag,
				null);
		SecretKey secretKey = secretKeyEntry.getSecretKey();

		// 声明原文
		byte[] plain = new byte[plainLen];

		byte[] iv = null;

		// 根据不同mode值进行判断，从而执行相应操作

		// 当模式为AES/CBC时 iv的 值为16位的数组
		if (Mode.contains("AES/CBC")) {
			iv = new byte[16];
			new Random().nextBytes(iv);
		}
		// 当模式为DESede/CBC时 iv的 值为8位的数组
		else if (Mode.contains("DESede/CBC")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		}
		// 当模式为3DES/CBC时 iv的 值为8位的数组
		else if (Mode.contains("3DES/CBC")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		}
		// 实例化加密对象
		Cipher cipher = Cipher.getInstance(Mode, "SwxaJCE");
		// 如果模式与以上模式都不匹配
		if (iv != null) {
			cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
		} else {
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
		}

		// 声明一个数组 用于接收加密后的数据
		byte[] tTemp = cipher.doFinal(plain);
		System.out.println("CipherOut:" + Hex.toHexString(tTemp));

		return tTemp;
	}

}
