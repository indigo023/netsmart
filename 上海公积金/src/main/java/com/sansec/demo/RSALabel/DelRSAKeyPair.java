package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateException;


public class DelRSAKeyPair {


/**
 * @param labelFlag 标签
 * @throws KeyStoreException  密钥库异常
 * @throws NoSuchProviderException 没有这种支持者异常
 * @throws NoSuchAlgorithmException  没有该算法异常
 * @throws CertificateException   证书异常
 * @throws IOException IO流异常
 */
public static void delRSAKeyPair(String labelFlag) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException {
	//一、删除RSA密钥之前的准备工作

		//标签共有 ：RSA__$pr$essur_e00$1024\RSA__$pr$essur_e00$2048\RSA__$pr$essur_e00$4096\RSA__$pr$essur_e00$10241
		//在这以RSA__$pr$essur_e00$1024为例子，具体选择哪种标签以实际应用为准

		//声明密钥库对象
		KeyStore keyStore;

		//实例化密钥库
		keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		keyStore.load(null);
		
		//根据标签删除密钥对
		keyStore.deleteEntry(labelFlag);
}
}