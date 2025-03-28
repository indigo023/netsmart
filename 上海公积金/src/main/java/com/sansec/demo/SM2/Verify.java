package com.sansec.demo.SM2;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;

//SM2验证
public class Verify {

	/**
	 * @param publicKey 用于验签得公钥对象
	 * @param algorithm 用于验签得算法	签名验签的算法支持：  "SM3WithSM2"/"SHA256WithSM2"/"SHA384WithSM2"/"SHA512WithSM2"
	 * @param dataInput 需要签名 验签的数据
	 * @param out       签名值
	 * @return flag 返回验签结果
	 * @throws NoSuchAlgorithmException 该异常为找不到传入的签名算法
	 * @throws NoSuchProviderException  该异常为找不到传入的提供者
	 * @throws InvalidKeyException      该异常为传入的key无效
	 * @throws SignatureException       该异常为签名运算异常
	 */

	public static boolean verify(PublicKey publicKey, String algorithm, byte[] dataInput, byte[] out)
			throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException, SignatureException {

		// 实例化Signature对象；第一个参数为：算法标识；第二个参数为JCE提供者名
		Signature signature = Signature.getInstance(algorithm, "SwxaJCE");

		// 初始化Signature对象
		signature.initVerify(publicKey);

		// 更新数据
		signature.update(dataInput);

		// 得到验签的结果
		boolean flag = signature.verify(out);

		// 返回验签的结果
		return flag;
	}
}
