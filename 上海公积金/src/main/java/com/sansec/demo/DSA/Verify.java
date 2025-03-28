package com.sansec.demo.DSA;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;

//DSA验签
public class Verify {
	/**
	 * 
	 * @param kp 用于验签的密钥对对象；
	 * @param algorithm 验签算法
	 * @param dataInput 需要签名的数据
	 * @param out 签名运算后的数据
	 * @return  flag boolean类型的变量 验签成功为true ,失败则为false
	 *@throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException  该异常为找不到传入的提供者
	 * @throws InvalidKeyException   该异常为传入的key无效
	 * @throws SignatureException    该异常为签名运算异常
	 */
	public static boolean verify(PublicKey publicKey,String algorithm,byte[] dataInput,byte[] out) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException, SignatureException {
		
		//实例化Signature对象；第一个参数为：算法标识；第二个参数为JCE提供者名字 。
		 Signature signature = Signature.getInstance(algorithm, "SwxaJCE");
		 
		//初始化Signature对象
		signature.initVerify(publicKey);
		
		//更新数据
		signature.update(dataInput);
		
		//得到验签的结果
		boolean flag = signature.verify(out);
		
		//返回验签结果
		return flag;
	}
	
	
	
}

