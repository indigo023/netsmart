package com.sansec.demo.RSA;

import java.security.KeyPair;
import com.sun.org.apache.xml.internal.security.utils.Base64;

//RSA签名验签、加密解密示例
public class TestRSA {
	/**
	 * RSA算法的密钥长度支持：  1024、2048、3072、4096
	 * RSA签名验签的算法支持："SHA1WithRSA"/"SHA224WithRSA"/"SHA256WithRSA"/"SHA384WithRSA"/"SHA512WithRSA"
	 */
	public static void main(String[] args) throws Exception{
		//长度选择共有四个选择1024，2048，3072，4096 ，具体选择哪个长度以业务应用来选择
		int keylength=2048;

		//可获取密码设备内部或使用外部产生的密钥对，此示例临时采用外部产生的密钥对，实际业务中应该从密码设备或其他途径获取
		KeyPair kp=GenerateExternalKeypair.getKeyPair(keylength);
		
		//签名验签加密解密的测试
		//等待验签的数据
		byte[] dataInput = "ALICE123@YAHOO.COM".getBytes();

		//RSA签名验签的算法有很多，在这里以SHA1WithRSA为例，进行签名验签运算
		String signalg="SHA1WithRSA";
		System.out.println("需要签名的数据 : " + new String(dataInput));

		//签名
		byte[] out=Sign.sign(kp.getPrivate(), signalg, dataInput);
		System.out.println("签名后的数据"+Base64.encode(out));

		//验签
		boolean flag=Verify.verify(kp.getPublic(), signalg, dataInput, out);
		System.out.println("验签的结果: "+flag);

		//外部RSA密钥加解密测试
		//声明明文变量
		byte[] plain ="hello".getBytes();
		String transformation = "RSA/ECB/PKCS1Padding";
		System.out.println("明文为:"+(new String(plain)));

		//加密后的密文为
		byte[] encData=Encrypt.encrypt(kp.getPublic(),plain, transformation);
		System.out.println("Base64后的密文："+Base64.encode(encData));


		//解密操作
		byte[] plain2=Decrypt.decrypt(kp.getPrivate(),encData, transformation);
		System.out.println("解密得到的明文为:"+(new String(plain2)));
	}
}