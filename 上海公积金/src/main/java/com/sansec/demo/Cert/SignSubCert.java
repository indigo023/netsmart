package com.sansec.demo.Cert;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.Date;

import com.sansec.asn1.x509.X509Extensions;
import com.sansec.jce.X509Principal;
import com.sansec.x509.X509V3CertificateGenerator;
import com.sansec.x509.extension.AuthorityKeyIdentifierStructure;

public class SignSubCert {

	/**
	 * @param subjectDN 接收方DN
	 * @param subjectPublicKey 接收方公钥
	 * @param issuerCert 签发者DN
	 * @param issuerPrivateKey 签发者私钥
	 * @param validityDays 有效天数
	 * @return
	 * @throws CertificateEncodingException 该异常为证书编码异常
	 * @throws InvalidKeyException  该异常为传入的密钥无效
	 * @throws IllegalStateException 该异常为 非法状态异常
	 * @throws NoSuchAlgorithmException 没有这种算法的异常
	 * @throws SignatureException  该异常为签名异常
	 * @throws CertificateParsingException 该异常为证书解析异常
	 */
	public static X509Certificate signSubCert(String subjectDN, PublicKey subjectPublicKey, X509Certificate issuerCert, PrivateKey issuerPrivateKey, int validityDays) throws CertificateEncodingException, InvalidKeyException, IllegalStateException, NoSuchAlgorithmException, SignatureException, CertificateParsingException {
		X509V3CertificateGenerator v3CertGen = new X509V3CertificateGenerator();
		v3CertGen.setSerialNumber(CreateSerialNum.createSerialNum());
		v3CertGen.setIssuerDN(issuerCert.getSubjectX500Principal());
		v3CertGen.setSubjectDN(new X509Principal(subjectDN));
		Date start = new Date(System.currentTimeMillis() - 0);
		v3CertGen.setNotBefore(start);
		Date end = new Date(System.currentTimeMillis() + (1000L * 60 * 60 * 24 * validityDays));
		v3CertGen.setNotAfter(end);
		v3CertGen.setPublicKey(subjectPublicKey);
		String signAlgorithm = "SM3WithSM2";
		if (issuerPrivateKey.getAlgorithm().equals("RSA")) {
			signAlgorithm = "SHA1WithRSA";
		}
		v3CertGen.setSignatureAlgorithm(signAlgorithm);
		v3CertGen.addExtension(X509Extensions.AuthorityKeyIdentifier, false, new AuthorityKeyIdentifierStructure(issuerCert));
		X509Certificate  subCA_Cert = v3CertGen.generate(issuerPrivateKey);
		return subCA_Cert;
	}
}