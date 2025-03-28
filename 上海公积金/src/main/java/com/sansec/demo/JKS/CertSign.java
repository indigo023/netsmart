package com.sansec.demo.JKS;

import java.io.ByteArrayInputStream;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Date;
import com.sansec.asn1.ASN1Primitive;
import com.sansec.asn1.x509.AuthorityKeyIdentifier;
import com.sansec.asn1.x509.SubjectKeyIdentifier;
import com.sansec.asn1.x509.SubjectPublicKeyInfo;
import com.sansec.asn1.x509.X509Extensions;
import com.sansec.asn1.x509.X509Name;
import com.sansec.x509.X509V3CertificateGenerator;


public class CertSign {
	
	public static BigInteger serialNumber = BigInteger.valueOf(1);
	
	/**
	 * @param rootKeyPair CA根密钥对
	 * @param userPublicKey   用户公钥
	 * @param issuerDN       签发者主题
	 * @param subjectDN      用户主题
	 * @return
	 * @throws Exception
	 */
	public static X509Certificate genSm2Cert(KeyPair rootKeyPair, PublicKey userPublicKey, String issuerDN, String subjectDN) throws Exception {
		X509V3CertificateGenerator certGen = new X509V3CertificateGenerator();
		// 设置好证书生成器中的"签发者DN"
		certGen.setIssuerDN(new X509Name(issuerDN));
		
		// 设置好证书生成器中的"接收方DN"
		certGen.setSubjectDN(new X509Name(subjectDN));
		
		// 设置好一些扩展字段,包括签发者和
		// 接收者的公钥标识
		certGen.addExtension(X509Extensions.SubjectKeyIdentifier, false, createSubjectKeyId(userPublicKey));
		certGen.addExtension(X509Extensions.AuthorityKeyIdentifier, false, createAuthorityKeyId(rootKeyPair.getPublic()));
		
		// 设置证书的有效期和序列号
		Date startDate = new Date();
		Date endDate = new Date();
		endDate.setYear(startDate.getYear()+1);
		certGen.setNotBefore(startDate);
		certGen.setNotAfter(endDate);
		certGen.setSerialNumber(serialNumber);
		certGen.setSignatureAlgorithm("SM3WithSM2");
		certGen.setPublicKey(userPublicKey);
		
		X509Certificate cert = null;
		
		// CA私钥签发证书
		cert = certGen.generate(rootKeyPair.getPrivate());
		
		//返回证书
		return cert;
	}

	/**
	 *
	 * @param rootKeyPair CA根密钥对
	 * @param userPublicKey 用户公钥
	 * @param issuerDN 签发者主题
	 * @param subjectDN 用户主题
	 * @return
	 * @throws Exception
	 */
	public static X509Certificate genRsaCert(KeyPair rootKeyPair, PublicKey userPublicKey, String issuerDN, String subjectDN) throws Exception  {
		X509V3CertificateGenerator certGen = new X509V3CertificateGenerator();
		// 设置好证书生成器中的"签发者DN"
		certGen.setIssuerDN(new X509Name(issuerDN));
		
		// 设置好证书生成器中的"接收方DN"
		certGen.setSubjectDN(new X509Name(subjectDN));
		
		// 设置好一些扩展字段,包括签发者和
		// 接收者的公钥标识
		// 设置证书的有效期和序列号
		Date startDate = new Date();
		Date endDate = new Date();
		endDate.setYear(startDate.getYear()+1);
		certGen.setNotBefore(startDate);
		certGen.setNotAfter(endDate);
		certGen.setSerialNumber(serialNumber);
		certGen.setSignatureAlgorithm("SHA1WithRSA");
		certGen.setPublicKey(userPublicKey);
		// 如果以上一切都正常地话,就可以生成证书了
		X509Certificate cert = null;
		// CA私钥签发证书
		cert = certGen.generate(rootKeyPair.getPrivate());
		return cert;
	}

	private static SubjectKeyIdentifier createSubjectKeyId(PublicKey pubKey) throws Exception {
		SubjectKeyIdentifier authKeyId = null;
		SubjectPublicKeyInfo info = SubjectPublicKeyInfo.getInstance(ASN1Primitive.fromByteArray(pubKey.getEncoded()));
		authKeyId = new SubjectKeyIdentifier(info.getEncoded());

		return authKeyId;
	}

	private static AuthorityKeyIdentifier createAuthorityKeyId(PublicKey pubKey) throws Exception {
		AuthorityKeyIdentifier authKeyId = null;
		ByteArrayInputStream bIn = new ByteArrayInputStream(pubKey.getEncoded());
		SubjectPublicKeyInfo info = SubjectPublicKeyInfo.getInstance(ASN1Primitive.fromByteArray(pubKey.getEncoded()));
		authKeyId = new AuthorityKeyIdentifier(info);

		return authKeyId;
	}
}
