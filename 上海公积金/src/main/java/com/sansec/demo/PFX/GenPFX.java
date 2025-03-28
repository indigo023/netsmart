package com.sansec.demo.PFX;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.cert.Certificate;
import com.sansec.util.encoders.Base64;

public class GenPFX {
	/**
	 * 根据根证书路径、根密钥索引、用户公钥证书、用户密钥对KeyStore、Pfx的PassWord
	 * 
	 * @param userCertPath
	 *            --用户证书路径
	 * @param userKeyStore
	 *            --用户密钥库
	 * @param userKSPassword
	 *            --用户密钥库密码
	 * @param alias
	 *            --用户密钥库别名
	 * @param pfxSavePath
	 *            --Pfx保存路径
	 * */
	public static void genPfxCert(KeyPair kp,String alg,int keyLen,String subjectDN,String userKSPassword, String pfxSavePath)
					throws Exception {
		Certificate[] chain = null;
		if(alg.equals("RSA")) {
			Certificate cert = GenSelfCert.genSelfCert(alg, kp, subjectDN);
			chain = new Certificate[]{cert};
		}else {
			Certificate cert = GenSelfCert.genSelfCert(alg, kp, subjectDN);
			chain = new Certificate[]{cert};
		}
		// 创建Pfx
		String pString = createKeyStore(kp.getPrivate(), userKSPassword, chain);
		byte pfxByte[] = Base64.decode(pString);
		PrintStream out = new PrintStream(pfxSavePath);
		out.write(pfxByte);
		out.close();
//		System.out.println("ok");
		return;
	}
	/**
	 * 创建Pfx证书
	 * 
	 * 
	 * 注意：Base64编码pfx文件无法在windows系统打开
	 * 
	 * @param key
	 *            -- 用户私钥
	 * @param password
	 *            -- Pfx证书密码
	 * @param chain
	 *            -- 证书数组
	 * @return String -- PfxBase64编码字符串
	 * */
	private static String createKeyStore(Key key, String password,
			Certificate[] chain) throws Exception {
		String alias = "pfx";
		char[] pass = password.toCharArray();
		KeyStore keyStore = KeyStore.getInstance("pkcs12", "SwxaJCE");
		keyStore.load(null, pass);
		keyStore.setKeyEntry(alias, key, pass, chain);
		ByteArrayOutputStream fos = new ByteArrayOutputStream();
		keyStore.store(fos, pass);
		fos.close();
		return new String(Base64.encode(fos.toByteArray()));
	}
}
