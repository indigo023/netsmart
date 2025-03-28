package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class Verify {
	/**
	 * @param labelFlag  标签
	 * @param signMode  签名模式
	 * @param plain   原文
	 * @param signOut 签名结果
	 * @throws KeyStoreException 密钥库异常
	 * @throws NoSuchProviderException 没有这种支持者异常
	 * @throws NoSuchAlgorithmException 没有这种算法异常
	 * @throws CertificateException   签名异常
	 * @throws IOException			IO流异常
	 * @throws UnrecoverableEntryException 不可恢复的条目异常
	 * @throws InvalidKeyException    无效密钥的异常
	 * @throws SignatureException  签名异常
	 */
	public static void pubKeyVerify(String labelFlag, String signMode, byte[] plain,byte[] signOut) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableEntryException, InvalidKeyException, SignatureException  {
		
			//实例化密钥库对象
		    KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		    //加载密钥库
			keyStore.load(null);
			//生成解密运算用的密钥
			SwLabelKeyStore.RSAKeyPairEntry rsaKeyPairEntry = (SwLabelKeyStore.RSAKeyPairEntry) keyStore.getEntry(labelFlag, null);
			
			//得到公钥
			PublicKey pubKey = rsaKeyPairEntry.getPubKey();
			
			//实例化验签对象
			Signature inSignatue = Signature.getInstance(signMode, "SwxaJCE");
			
			//进行验签操作
			inSignatue.initVerify(pubKey);
			inSignatue.update(plain);
			
			//验证是否验签成功
			boolean flag = inSignatue.verify(signOut);
			
			//输出验签结果
			System.out.println("Verify：" + flag);
	
	}
}
