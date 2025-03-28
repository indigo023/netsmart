package com.sansec.demo.SymmertryLabel;

import java.security.KeyStore;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import com.sansec.devicev4.util.BytesUtil;
import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;
import com.sansec.util.encoders.Hex;

public class KeyEncDecGCM {
	/**
	 * @param labelFlag  标签
	 * @param plainLen   原文长度
	 * @param addisnull   add 是否为空
	 * @throws Exception
	 */
	public static void keyEncDecGCM(String labelFlag, int plainLen, boolean addisnull) throws Exception {
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		keyStore.load(null);
		
		SwLabelKeyStore.SecretKeyEntry secretKeyEntry = (SwLabelKeyStore.SecretKeyEntry) keyStore.getEntry(labelFlag, null);
		SecretKey secretKey = secretKeyEntry.getSecretKey();
		
		byte[] plain = new byte[plainLen];
		if (plainLen == 0) {
			plain = null;
		} else {
			new Random().nextBytes(plain);
			System.out.println(Hex.toHexString(plain));
		}
		
		byte[] add = BytesUtil.hex2bytes("c7d632bf6da20f1813c2474f26d800c6a503f1135e48f0d2ece4578975f62f19a5eb17e8e5c180badf67d52fa20541e91bb6c9b29883e9f784a715f07e12f13f");
		
		String Mode = "AES/GCM/NoPadding";
		
		byte[] iv = null;
		//当模式为AES时 iv的 值为16位的数组
		if (Mode.contains("AES")) {
			iv = new byte[16];
			new Random().nextBytes(iv);
		//当模式为DESede时 iv的 值为8位的数组
		} else if (Mode.contains("DESede")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		//当模式为3DES时 iv的 值为8位的数组
		} else if (Mode.contains("3DES")) {
			iv = new byte[8];
			new Random().nextBytes(iv);
		}
		//声明加密对象
		Cipher cipher = Cipher.getInstance(Mode, "SwxaJCE");
		
		//初始化加密对象
		if (iv != null) {
			cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
		} else {
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
		}
		//
		cipher.updateAAD(addisnull ? null : add);
		//更新原文数据
		cipher.update(plain);
		//加密操作
		byte[] tTemp = cipher.doFinal();

		//声明解密对象
		cipher = Cipher.getInstance(Mode, "SwxaJCE");
		//初始化解密
		if (iv != null) {
			cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
		} else {
			cipher.init(Cipher.DECRYPT_MODE, secretKey);
		}
		//
		cipher.updateAAD(add);
		
		//更新数据
		cipher.update(tTemp);
		// 声明一个byte 型的数组，用于接收解密后的数据
		byte[] tResult = cipher.doFinal();
		
	}
	
}
