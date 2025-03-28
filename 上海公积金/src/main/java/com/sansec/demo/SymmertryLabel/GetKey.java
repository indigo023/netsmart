package com.sansec.demo.SymmertryLabel;

import java.security.KeyStore;

import javax.crypto.SecretKey;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class GetKey {
	/**
	 * @param labelFlag 标签
	 * @throws Exception
	 */
	public static void getKey(String labelFlag) throws Exception {
		//实例化密钥库
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);
		
		//生成secretKeyEntry对象
		SwLabelKeyStore.SecretKeyEntry secretKeyEntry = (SwLabelKeyStore.SecretKeyEntry) keyStore.getEntry(labelFlag, null);
		
		SecretKey secretKey = secretKeyEntry.getSecretKey();
		
		
	}
}
