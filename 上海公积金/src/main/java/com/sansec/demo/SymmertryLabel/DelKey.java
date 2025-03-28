package com.sansec.demo.SymmertryLabel;

import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateException;

public class DelKey {



	/**
	 * @param labelFlag  标签
	 * @throws KeyStoreException 密钥库异常
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws CertificateException   证书异常
	 * @throws IOException   IO流异常
	 */
	public static void delKey(String labelFlag) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException {
		
		//声明密钥库对象
		KeyStore keyStore;

		//实例化密钥库对象
		keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);
		
		//通过标签来删除密钥库里的密钥
		keyStore.deleteEntry(labelFlag);
		
	}
}
