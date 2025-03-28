package com.sansec.demo.Cert;

import com.sansec.devicev4.util.PrintUtil;

import java.security.KeyPair;
import java.security.Signature;
import java.security.cert.X509Certificate;


public class CertificateTest {
	public static void main(String[] args) throws Exception {
		//声明算法  RSA SM2
		String alg="SM2";
		int bitlen=256;
		String subjectDN = "C=cn,ST=bj,L=beijing,O=o1,OU=ou1,CN=localhost";
		String issuerDN = "C=cn,ST=bj,L=beijing,O=o1,OU=ou1,CN=I am a rootCA";

		System.out.println("------ 产生" + alg + "根证书 ------");
		//root CA 生成根密钥对
		KeyPair rootkeypair = com.sansec.demo.SM2.GenerateExternalKeypair.getKeyPair();
		if(rootkeypair!=null) {
			System.out.println("根密钥对生成成功");
		}else {
			System.out.println("根密钥对生成失败");
		}

		System.out.println("生成密钥成功.");
		System.out.println("公钥：\n" + PrintUtil.toHexString(rootkeypair.getPublic().getEncoded()));
		System.out.println("私钥：\n" + PrintUtil.toHexString(rootkeypair.getPrivate().getEncoded()));

		//生成根证书
		X509Certificate rootCert = SignRootCert.signRootCert(issuerDN, 365, rootkeypair);
		//进行判断
		if(rootCert!=null) {
			System.out.println("成功");
		}else {
			System.out.println("失败");
		}
		System.out.println("证书：\n" + PrintUtil.toHexString(rootCert.getEncoded()));

		// sub CA 生成子证书
		System.out.println("------ 产生" + alg + "子证书 ------");
		KeyPair subkeypair = com.sansec.demo.SM2.GenerateExternalKeypair.getKeyPair();
		System.out.println("生成密钥成功.");
		System.out.println("公钥：\n" + PrintUtil.toHexString(subkeypair.getPublic().getEncoded()));
		System.out.println("私钥：\n" + PrintUtil.toHexString(subkeypair.getPrivate().getEncoded()));
		X509Certificate subCert = SignSubCert.signSubCert(subjectDN, subkeypair.getPublic(), rootCert, rootkeypair.getPrivate(), 365);
		System.out.println("生成子证书成功.");
		System.out.println("证书：\n" + PrintUtil.toHexString(subCert.getEncoded()));

		//解析证书
		//证书验证
		// 实例化Signature对象；第一个参数为：算法标识；第二个参数为JCE提供者名
		System.out.println(subCert.getSigAlgName());
		Signature signature = Signature.getInstance(subCert.getSigAlgName(), "SwxaJCE");
		signature.initVerify(rootCert);
		signature.update(subCert.getTBSCertificate());
		boolean flag = signature.verify(subCert.getSignature());
		System.out.println(""+flag);
	}


}
