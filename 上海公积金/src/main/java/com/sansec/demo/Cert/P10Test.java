package com.sansec.demo.Cert;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import com.sansec.asn1.x509.X509Name;
import com.sansec.jce.PKCS10CertificationRequest;
import com.sansec.util.encoders.Hex;

public class P10Test {
	public static void main(String[] args) throws Exception {
		KeyPairGenerator kpg = KeyPairGenerator.getInstance("SM2", "SwxaJCE");
		kpg.initialize(256);
		KeyPair KeyPair = kpg.genKeyPair();
		String subjectDN="C=CN,CN=test"; 
		String signatureAlgorithm="SM3WithSM2";
		X509Name subject = new X509Name(subjectDN);
		PrivateKey privateKey=KeyPair.getPrivate();
		PublicKey publicKey=KeyPair.getPublic();
		PKCS10CertificationRequest csr = new PKCS10CertificationRequest(signatureAlgorithm, subject, publicKey, null, privateKey, "SwxaJCE");
		System.out.println(Hex.toHexString(csr.getEncoded()));

	}




}