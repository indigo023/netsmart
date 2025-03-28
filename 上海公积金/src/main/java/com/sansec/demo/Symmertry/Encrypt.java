package com.sansec.demo.Symmertry;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;

import com.sansec.util.encoders.Hex;

//对称加密
public class Encrypt {
	/**
	 * @param alg 解密算法  SM4/SM1/3DES/AES/SSF33
	 * @param mode 解密算法的模式  ECB/CBC
	 * @param padding 填充模式 NOPADDING/PKCS5PADDING
	 * @param key  加密密钥
	 * @param plain  原文
	 * @return tTemp 加密后的数据
	 * @throws InvalidKeyException 该异常为传入的key无效
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 * @throws NoSuchPaddingException 该异常通常为没有这种填充模式
	 * @throws IllegalBlockSizeException 该异常为非法锁定大小的异常
	 * @throws BadPaddingException  该异常通常为算法使用的Provider不一致
	 * @throws InvalidAlgorithmParameterException 该异常通常为安装的jdk中jre的以来有问题、没有ssl支持的相关证书包 
	 */
	public static byte[] encrypt(String alg, String mode, String padding,Key key, byte[] plain) throws NoSuchAlgorithmException, NoSuchProviderException,
	NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidKeyException, InvalidAlgorithmParameterException {

		byte[] iv = Hex.decode("ab5df51f6f05f8a1c3cc17acacacacac");
		byte[] add = Hex.decode("c7d632bf6da20f1813c2474f26d800c6a503f1135e48f0d2ece4578975f62f19a5eb17e8e5c180badf67d52fa20541e91bb6c9b29883e9f784a715f07e12f13f");

		//声明加密模式
		String transformation = alg + "/" + mode + "/" + padding;
		if (alg == "3DES") {
			iv = Hex.decode("ab5df51f6f05f8a1");
		}

		//实例化加密对象
		Cipher cipher = Cipher.getInstance(transformation, "SwxaJCE");

		//根据mode的取值进行判断，并执行相应的操作
		if (mode == "CBC" || mode == "GCM" || mode == "CFB" || mode == "OFB") {
			cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
		} else {
			cipher.init(Cipher.ENCRYPT_MODE, key);
		}

		if (mode == "GCM") {
			cipher.updateAAD(add);
		}
		//进行加密
		byte[] tTemp = cipher.doFinal(plain);
		//返回加密结果
		return tTemp;

	}

}



