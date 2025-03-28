package com.sansec.demo.JKS;

import java.io.FileOutputStream;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.cert.Certificate;


public class GenKeyStore {
	/**
	 * @param jksPath jks的路径
	 * @param jksType jks的类型
	 * @param password 密码
	 * @param alias  别名
	 * @param alg  算法名
	 * @param keyLen 密钥长度
	 * @param subjectDN 用户主题
	 * @throws Exception
	 */
	public static void genKeyStore(String jksPath, String jksType, String password, String alias, String alg, int keyLen, String subjectDN) throws Exception  {
		System.out.println("------ 产生[" + jksType+" "+alg+ "]密钥库 ------");
		String provider = "SwxaJCE";
		FileOutputStream stream = new FileOutputStream(jksPath);
		//实例化密钥库对象
		KeyStore ks = KeyStore.getInstance(jksType, provider);
		//加载密钥库
		ks.load(null, password.toCharArray());
		//根据不同的算法执行相应操作
		if(alg.equals("RSA")) {
			KeyPair kp = com.sansec.demo.RSA.GenerateExternalKeypair.getKeyPair(keyLen);
			Certificate cert = GenSelfCert.genSelfCert(alg, kp, subjectDN);
			Certificate[] chain = new Certificate[]{cert};
			ks.setKeyEntry(alias, kp.getPrivate(), password.toCharArray(), chain);
			ks.store(stream, password.toCharArray());
			System.out.println("输出位置："+jksPath);
			stream.close();
		}else {
			KeyPair kp = com.sansec.demo.SM2.GenerateExternalKeypair.getKeyPair();
			Certificate cert = GenSelfCert.genSelfCert(alg, kp, subjectDN);
			Certificate[] chain = new Certificate[]{cert};
			ks.setKeyEntry(alias, kp.getPrivate(), password.toCharArray(), chain);
			ks.store(stream, password.toCharArray());
			System.out.println("输出位置："+jksPath);
			stream.close();
		}
	}
}
