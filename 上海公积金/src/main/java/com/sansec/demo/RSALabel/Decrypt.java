package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;

public class Decrypt {
/**
 * @param rsaCipherMode rsa的加密模式
 * @param labelFlag    标签
 * @param keyLen    密钥长度
 * @param signMode  签名模式
 * @return
 * @throws KeyStoreException
 * @throws NoSuchProviderException  该异常为找不到传入的提供者
 * @throws NoSuchAlgorithmException 该异常为找不到传入的解密算法
 * @throws CertificateException   证书异常
 * @throws IOException           IO流异常
 * @throws UnrecoverableEntryException 
 * @throws NoSuchPaddingException   该异常通常为没有这种填充模式
 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
 * @throws BadPaddingException  该异常通常为算法使用的Provider不一致
 * @throws InvalidAlgorithmParameterException 该异常通常为安装的jdk中jre的以来有问题、没有ssl支持的相关证书包 
 */
public static byte[] decrypt(String rsaCipherMode ,String labelFlag,int keyLen,String signMode,byte[] encadata) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, CertificateException, IOException, UnrecoverableEntryException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException { 
	//实例化密钥库对象
	KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
	
	// 加载密钥库
	keyStore.load(null);
	
	//产生用于加解密操作的密钥对
	SwLabelKeyStore.RSAKeyPairEntry rsaKeyPairEntry = (SwLabelKeyStore.RSAKeyPairEntry) keyStore.getEntry(labelFlag, null);
	
	//生成对应的私钥
	PrivateKey privKey = rsaKeyPairEntry.getPrivKey();
	
	//实例化解密对象
	Cipher cipher = Cipher.getInstance(rsaCipherMode, "SwxaJCE");
	
	//初始化解密对象
	cipher.init(Cipher.DECRYPT_MODE, privKey);
	
	//声明一个数组用于存放解密后的数据
	byte[] tResult = cipher.doFinal(encadata);
	
	//返回解密的结果
	return tResult;
}
}
