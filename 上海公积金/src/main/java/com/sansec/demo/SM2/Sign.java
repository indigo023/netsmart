package com.sansec.demo.SM2;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;

//SM2签名
public class Sign {

	/**
	 * @param privateKey 用于签名运算的私钥
	 * @param algorithm  签名算法支持："SM3WithSM2"/"SHA256WithSM2"/"SHA384WithSM2"/ "SHA512WithSM2"
	 * @param dataInput  需要签名验签的数据
	 * @return out       签名值   
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException  该异常为找不到传入的提供者
	 * @throws InvalidKeyException   该异常为传入的key无效
	 * @throws SignatureException    该异常为签名运算异常
	 */
	public static byte[] sign(PrivateKey privateKey,String algorithm,byte[] dataInput) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException, SignatureException{ 
		//实例化Signature对象；第一个参数为：算法标识；第二个参数为JCE提供者名字 
		Signature signature = Signature.getInstance(algorithm, "SwxaJCE");

		//初始化Signature对象
		signature.initSign(privateKey);

		//更新要签名的数据
		signature.update(dataInput);

		//进行运算，得到签名后的结果
		byte[] out = signature.sign();

		//返回签名结果
		return out;
	}


}