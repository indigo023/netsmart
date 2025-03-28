package com.sansec.demo.DSA;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import com.sun.org.apache.xml.internal.security.utils.Base64;

//DSA签名验签示例
public class TestDSA {

	public static void main(String[] args) throws Exception{
		// DSA算法签名验签测试
		//长度选择共有四个选择1024，2048，3072，4096 ，具体选择哪个长度以业务应用来选择
		int keylength=2048;
		
		//GenerateExternalKeypair 这个对象是sm2包中的生成外部密钥的类 在此直接调用其中的生成外部密钥的算法
		KeyPair kp = GenerateExternalKeypair.getKeyPair(keylength);

		// 签名验签测试
		// 等待验签的数据,具体的数据由
		byte[] dataInput = "hello world".getBytes();

		// 签名验签的算法集合
		// SHA1WithDSA /SHA384WithDSA/SHA512WithDSA /SHA224WithDSA/SHA256WithDSA
		String signalg="SHA1WithDSA";
		System.out.println("需要签名的数据 : " + new String(dataInput));

		// 签名
		PrivateKey privateKey=kp.getPrivate();
		PublicKey publicKey=kp.getPublic();
		byte[] out = Sign.sign(privateKey, signalg, dataInput);
		System.out.println("签名后的数据" + Base64.encode(out));

		// 验签
		boolean flag = Verify.verify(publicKey, signalg, dataInput, out);
		System.out.println("验签的结果: " + flag);

	}

}
