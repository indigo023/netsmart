package com.sansec.demo.PBKDF2;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;

import com.sansec.jcajce.spec.SwPBKDF2KeySpec;
public class GetPBKDF2{

	/**
	 * @param password 密码
	 * @param salt
	 * @param alg 生成密钥作用的算法
	 * @return
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws InvalidKeySpecException  该异常无效密钥规范
	 * @throws NoSuchProviderException 该异常为找不到传入的提供者
	 */
	public static SecretKey getPBKDF2(String password, String salt,String alg) throws NoSuchAlgorithmException,
	InvalidKeySpecException, NoSuchProviderException {
		
		
		//将16进制字符串形式的salt转换成byte数组
		byte[] bytes = salt.getBytes();
		
		
		KeySpec spec = new SwPBKDF2KeySpec(password.toCharArray(), bytes, 4096, 16 * 8); 

		//生成密钥工厂对象
		SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance(alg, "SwxaJCE");

		// 生成密钥
		SecretKey key = secretKeyFactory.generateSecret(spec);
		

		return key;
}
}