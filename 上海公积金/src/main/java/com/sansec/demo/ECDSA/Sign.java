package com.sansec.demo.ECDSA;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;

public class Sign {

	
	/**
	 * @param privateKey 用于签名运算的私钥
	 * @param algorithm  用于签名的算法
	 * @param dataInput  签名的数据
	 * @return out       返回签名结果
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException  该异常为找不到传入的提供者
	 * @throws InvalidKeyException   该异常为传入的key无效
	 * @throws SignatureException    该异常为签名运算异常
	 */
	public static byte[] sign(PrivateKey privateKey,String algorithm,byte[] dataInput) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException, SignatureException{
		
		
			//实例化Signature对象；第一个参数为：算法标识；第二个参数为JCE提供者名字 。
		    Signature signature = Signature.getInstance(algorithm, "SwxaJCE");
		    
			//初始化Signature对象
			signature.initSign(privateKey);
			
			//更新要签名的数据
			signature.update(dataInput);
			
			//进行运算，得到加密后的结果
			byte[] out = signature.sign();
			
			//返回签名结果
		    return out;
	}

}
