package com.sansec.demo.Cert;

import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.Date;
import com.sansec.asn1.x509.BasicConstraints;
import com.sansec.asn1.x509.X509Extensions;
import com.sansec.asn1.x509.X509Name;
import com.sansec.x509.X509V3CertificateGenerator;

public class SignRootCert {

	/**
	 * @param issuerDN  签发者DN
	 * @param validityDays  有效天数
	 * @param rootkeypair 根密钥对
	 * @return
	 * @throws CertificateEncodingException 该异常为证书编码异常
	 * @throws InvalidKeyException  该异常为传入的密钥无效
	 * @throws IllegalStateException 该异常为 非法状态异常
	 * @throws NoSuchAlgorithmException 没有这种算法的异常
	 * @throws SignatureException  该异常为签名异常
	 */
	public static X509Certificate signRootCert(String issuerDN, int validityDays, KeyPair rootkeypair) throws CertificateEncodingException, InvalidKeyException, IllegalStateException, NoSuchAlgorithmException, SignatureException {
		//声明签发者DN
		String subjectDN = issuerDN;

		X509V3CertificateGenerator v3CertGen = new X509V3CertificateGenerator();
		v3CertGen.setSerialNumber(CreateSerialNum.createSerialNum());
		Date start = new Date(System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 0);
		v3CertGen.setNotBefore(start);
		Date end = new Date(System.currentTimeMillis() + (1000L * 60 * 60 * 24 * validityDays));
		v3CertGen.setNotAfter(end);
		v3CertGen.setPublicKey(rootkeypair.getPublic());

		//声明签名的算法
		String signAlgorithm = "SM3WithSM2";
		if (rootkeypair.getPrivate().getAlgorithm().equals("RSA")) {
			signAlgorithm = "SHA1WithRSA";
		}

		v3CertGen.setSignatureAlgorithm(signAlgorithm);

		//v3CertGen.addExtension(X509Extensions.KeyUsage, false, useUsage);
		// 设置好证书生成器中的"签发者DN"
		v3CertGen.setIssuerDN(new X509Name(subjectDN));

		// 设置好证书生成器中的"接收方DN"
		v3CertGen.setSubjectDN(new X509Name(subjectDN));
		X509Certificate cert = null;
		v3CertGen.addExtension(X509Extensions.BasicConstraints, false, new BasicConstraints(false));//BasicConstraints的参数如果是true表示CA证书，否则用户证书
		cert = v3CertGen.generate(rootkeypair.getPrivate());
		return cert;

	}

}
