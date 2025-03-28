package com.sansec.demo.Symmertry;

import com.sansec.jce.provider.SwxaProvider;
import com.sun.org.apache.xml.internal.security.utils.Base64;

import java.security.Key;
import java.security.Security;

//对称算法加密、解密示例
public class TestSymmertry {
	/**
	 * 支持的算法及模式：
	 * SM4/SM1/SSF33 	ECB/CBC
	 * AES           	ECB/CBC/CFB/OFB
	 * 3DES           	ECB/CBC/CFB/OFB/GCM
	 *
	 * 算法支持的密钥长度：
	 * SM4/SM1/SSF33	128
	 * AES				128/256
	 * 3DES				64/128/192
	 *
	 * 支持的填充模式：		NOPADDING/PKCS5PADDING
	 */
	public static void main(String[] args) throws Exception {

		if (Security.getProvider("SwxaJCE") == null) {
			System.out.println("添加");
			Security.addProvider(new SwxaProvider());
		}
		//声明加解密所用的算法，在此选用SM4为例子
		String alg="SM4";

		//生成外部密钥
		//int keylength=128;//密钥长度
		//Key key=GenerateExternalKey.genExtKey(alg, keylength);

		//构造内部密钥key对象
		int keyIndex = 1;//密钥索引号码
		Key key=GenerateInternalKey.genKey(alg,keyIndex);

		//声明原文，为加解密操作做准备
		byte[] plain="test#bWNz5/75eHge3SE+NfrcpXF0Hh+q9s09x/E+VW8jAYNi5ByqYKR8xWRsTmQ42pr0lANyh1u56p4KHMDegKlX2A==".getBytes();
		System.out.println("明文为:"+(new String(plain)));

		//SM4对称算法加解密模式在此选用ECB模式不填充 ，具体选择以实际应用中为准
		String mode="ECB";

		//选择填充模式，在此选择填充
		String padding="PKCS5PADDING";
		//String padding="NOPADDING";

		//进行加密操作
		byte[] encdataa=Encrypt.encrypt(alg,mode,padding, key, plain);
		System.out.println("Base64后的密文："+Base64.encode(encdataa));

		//进行解密操作
		byte[] plaina=Decrypt.decrypt(alg,mode,padding, key, encdataa);
		System.out.println("解密得到的明文为:"+(new String(plaina)));
	}



}
