package com.sansec.demo.SymmertryLabel;

import java.security.KeyStore;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class ImportKey {
	/**
	 * @param labelFlag  标签 
	 * @param alg    算法名称
	 * @param keyCode 密钥码 
	 * @throws Exception
	 */
	public static void importKey(String labelFlag, String alg, byte[] keyCode) throws Exception {
		
		//产生私钥对象
		SecretKey secretKey = new SecretKeySpec(keyCode, alg);
		//
		SwLabelKeyStore.SecretKeyEntry secretKeyEntry = new SwLabelKeyStore.SecretKeyEntry(secretKey);
		
		
		//生成密钥库对象
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);

		keyStore.setEntry(labelFlag, secretKeyEntry, null);
	}
}
