package com.sansec.demo.SM2;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import com.sun.org.apache.xml.internal.security.utils.Base64;

//sm2签名、验签示例
public class TestSM2 {
	/**
	 * 签名算法支持："SM3WithSM2"/"SHA256WithSM2"/"SHA384WithSM2"/"SHA512WithSM2"
	 */
	public static void main(String[] args) throws Exception  {
		
		//签名验签加密解密之前的准备工作
		
		//可获取密码设备内部或使用外部产生的密钥对，此示例临时采用外部产生的密钥对，实际业务中应该从密码设备或其他途径获取
		KeyPair kp=GenerateExternalKeypair.getKeyPair();
		//int keyIndex=1;//使用内部1号sm2密钥
		//KeyPair kp=GenerateInternalKeypair.getKeyPair(keyIndex);
		
		//声明公钥私钥
		PrivateKey privateKey=kp.getPrivate();
		PublicKey publicKey=kp.getPublic();
		
		
		//声明要签名的数据
		byte[] dataInput = "ALICE123@YAHOO.COM".getBytes();
		
	    //声明签名验签使用的算法，"SM3WithSM2"/"SHA256WithSM2"/"SHA384WithSM2"/ "SHA512WithSM2"
		String signalg="SM3WithSM2";
		
		//签名
		byte[] out=Sign.sign(privateKey,signalg, dataInput);
		System.out.println("签名后的数据"+Base64.encode(out));

		//验签
		boolean flag = Verify.verify(publicKey, signalg, dataInput, out);
		System.out.println("验签的结果: "+flag);
		
		//声明要加密的数据
		byte[] plain ="hello".getBytes();
		
		//加密
		byte[] encData=Encrypt.encrypt(publicKey, plain);
		System.out.println("Base64后的密文:"+Base64.encode(encData));
			
		//解密
		byte[] plain2=Decrypt.decrypt(privateKey, encData);
		System.out.println("解密得到的明文为:"+(new String(plain2)));
		
		
	}
}