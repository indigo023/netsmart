package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class GetRSAKeyPair {
	/**
	 * @param labelFlag  标签
	 * @throws KeyStoreException 密钥库异常
	 * @throws NoSuchProviderException 	找不到该支持者异常
	 * @throws NoSuchAlgorithmException 找不到这种算法异常
	 * @throws CertificateException   	证书异常
	 * @throws IOException 				IO流异常
	 * @throws UnrecoverableEntryException 不可恢复的条目异常
	 */
	public static void getRSAKeyPair(String labelFlag) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableEntryException  {
		
		//实例化密钥库对象
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);
		
		//生成密钥对
		SwLabelKeyStore.RSAKeyPairEntry rsaKeyPairEntry = (SwLabelKeyStore.RSAKeyPairEntry) keyStore.getEntry(labelFlag, null);
		
		//生成公钥私钥
		PrivateKey privKey = rsaKeyPairEntry.getPrivKey();
		PublicKey pubKey = rsaKeyPairEntry.getPubKey();
		
	}
}
