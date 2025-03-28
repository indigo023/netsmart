package com.sansec.demo.RSALabel;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;
import java.util.Random;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import com.sansec.jcajce.provider.keystore.label.SwLabelKeyStore;
import com.sansec.util.encoders.Hex;

public class Encrypt {
	/**
	 * @param rsaCipherMode rsa加密模式
	 * @param labelFlag    标签
	 * @param keyLen       密钥长度
	 * @return
	 * @throws KeyStoreException 密钥库异常
	 * @throws NoSuchProviderException  没有该支持者异常
	 * @throws NoSuchAlgorithmException 没有该算法异常
	 * @throws NoSuchPaddingException   没有这种填充模式异常
	 * @throws UnrecoverableEntryException 不可恢复的条目异常
	 * @throws CertificateException   证书异常
	 * @throws IOException   IO流异常
	 * @throws InvalidKeyException 无效密钥异常
	 * @throws IllegalBlockSizeException 非法块大小异常
	 * @throws BadPaddingException  错误的填充模式异常
	 */
	public static byte[] encrypt(String rsaCipherMode ,String labelFlag,int keyLen) throws KeyStoreException, NoSuchProviderException, NoSuchAlgorithmException, NoSuchPaddingException, UnrecoverableEntryException, CertificateException, IOException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
		//声明原文，长度为传入的keyLen的长度
		byte[] plainx = null;
		//对密钥长度进行判断
		if (keyLen != 0) {
			plainx = new byte[keyLen];
			new Random().nextBytes(plainx);
			plainx[0] = 0;
			System.out.println(Hex.toHexString(plainx));
		}
		//实例化密钥库
		KeyStore keyStore = KeyStore.getInstance("SWKSLabel", "SwxaJCE");
		
		//加载密钥库
		keyStore.load(null);
		 
		//根据标签密钥库生成一个密钥对
		SwLabelKeyStore.RSAKeyPairEntry rsaKeyPairEntry = (SwLabelKeyStore.RSAKeyPairEntry) keyStore.getEntry(labelFlag, null);
		
		//生成公钥
		PublicKey pubKey = rsaKeyPairEntry.getPubKey();
		
		//实例化加密对象
		Cipher cipher = Cipher.getInstance(rsaCipherMode, "SwxaJCE");
		
		//初始化加密对象
		cipher.init(Cipher.ENCRYPT_MODE, pubKey);
		
		//加密
		byte[] tTemp = cipher.doFinal(plainx);
		
		//返回存放加密后数据的数组
		return tTemp;
	}

		
}
