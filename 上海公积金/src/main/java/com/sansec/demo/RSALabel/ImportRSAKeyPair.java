package com.sansec.demo.RSALabel;

import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class ImportRSAKeyPair {
	/**
	 * @param labelFlag 证书
	 * @param hexPubKey 十六进制公钥
	 * @param hexPriKey 十六进制私钥
	 * @throws Exception
	 */
	public static void importRSAKeyPair(String labelFlag, byte[] hexPubKey,byte[] hexPriKey) throws Exception {
		//实例化密钥工厂
		KeyFactory keyFactory = KeyFactory.getInstance("RSA", "SwxaJCE");

		//
		X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(hexPubKey);
		PublicKey pubKey = keyFactory.generatePublic(x509EncodedKeySpec);
		
		//
		SwLabelKeyStore.RSAKeyPairEntry rsaKeyPairEntry = new SwLabelKeyStore.RSAKeyPairEntry(pubKey, null);
		
		//
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		keyStore.load(null);
		//
		keyStore.setEntry(labelFlag, rsaKeyPairEntry, null);

	}
}
