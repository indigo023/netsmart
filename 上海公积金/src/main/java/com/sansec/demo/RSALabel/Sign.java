package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;

import com.sansec.devicev4.util.BytesUtil;
import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class Sign {


	/**
	 * @param labelFlag  标签
	 * @param signMode  签名模式
	 * @return
	 * @throws KeyStoreException  密钥库异常 
	 * @throws NoSuchProviderException 没有这种支持者异常
	 * @throws NoSuchAlgorithmException  没有这种算法异常
	 * @throws CertificateException   证书异常
	 * @throws IOException          IO流异常
	 * @throws UnrecoverableEntryException 不可恢复的条目异常
	 * @throws InvalidKeyException  无效的密钥异常
	 * @throws SignatureException  签名异常
	 */
	public static byte[] pubKeySign(String labelFlag, String signMode) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableEntryException, InvalidKeyException, SignatureException  {
		 
		//声明原文
		byte[] plain="hello world,DSA test.".getBytes();
		
		
		//实例化keyStore对象
		 KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		 
		//加载密钥库对象
		 keyStore.load(null);
		 
		 //生成rsa密钥对
			SwLabelKeyStore.RSAKeyPairEntry rsaKeyPair = (SwLabelKeyStore.RSAKeyPairEntry) keyStore.getEntry(labelFlag, null);
		//生成私钥对象
			PrivateKey privKey = rsaKeyPair.getPrivKey();
		//实例化一个签名类对象
			Signature outSignatue = Signature.getInstance(signMode, "SwxaJCE");
		//初始化签名类
			outSignatue.initSign(privKey);
		//签名
			outSignatue.update(plain);
		//生成签名数组
			byte[] signOut = outSignatue.sign();
			System.out.println("Signature:\n" + BytesUtil.bytes2hex(signOut));
		//返回签名对象
			return signOut;
	}

}