package com.sansec.demo.JKS;

import java.security.KeyPair;
import java.security.cert.Certificate;

public class GenSelfCert {
	/**
	 * @param alg 算法名称
	 * @param keypair 密钥对
	 * @param subjectDN 接收者DN
	 * @return
	 * @throws Exception
	 */
	public static Certificate genSelfCert(String alg, KeyPair keypair, String subjectDN) throws Exception {
		
		Certificate cert = null;
		//如果算法是RSA 生成RSA的证书
		if (alg.equals("RSA")) {
			cert = CertSign.genRsaCert(keypair, keypair.getPublic(), subjectDN, subjectDN);
		} else {
			cert = CertSign.genSm2Cert(keypair, keypair.getPublic(),subjectDN, subjectDN);
		}
		
		return cert;
	}
}
