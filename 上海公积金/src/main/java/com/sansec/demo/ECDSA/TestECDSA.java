package com.sansec.demo.ECDSA;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;

import com.sansec.jce.provider.SwxaProvider;
import com.sun.org.apache.xml.internal.security.utils.Base64;

//ECDSA签名验签示例
public class TestECDSA{
	public static void main(String[] args) throws Exception {
		Security.addProvider(new SwxaProvider());
		//keysize支持：P-256/P-192 /P-224/ P-256 /P-384/ P-521/ K-163/ K-233/ K-283/ K-409/ K-571/ B-163/B-233/ B-283/ B-409 /B-571
		//String keysize="P-256";//在此选用的是keysize为P-256为例子，具体选用何值根据实际应用中去选择。
		String alg="ECDSA";
		String keysize="P-256";

		//根据指定的算法和密钥长度生成密钥对
		KeyPair kp=GenerateExternalKeypair.getKeyPair(alg,keysize);

		//生成公钥和私钥
		PrivateKey privateKey=kp.getPrivate();
		PublicKey publicKey=kp.getPublic();

		//签名验签测试
		//等待验签的数据
		byte[] dataInput = "hello world".getBytes();

		//签名算法模式支持："SHA1WithECDSA"/ "SHA384WithECDSA"/"SHA512WithECDSA"/"ECDSA"/"SHA256WithECDSA"
		String signalg="SHA1WithECDSA";

		//签名
		byte[] out=Sign.sign(privateKey, signalg, dataInput);
		System.out.println("签名后的数据"+Base64.encode(out));

		//验签
		boolean flag=Verify.verify(publicKey, signalg, dataInput, out);
		System.out.println("验签的结果: "+flag);
	}
}