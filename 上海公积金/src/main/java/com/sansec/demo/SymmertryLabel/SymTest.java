package com.sansec.demo.SymmertryLabel;

import com.sansec.devicev4.util.BytesUtil;

public class SymTest {

	public static void main(String[] args) throws Exception {

		//128/129/127/256/257/255/192/193
		byte[] keyCode_128 = BytesUtil.hex2bytes("54BF63982B62E1FDC4914189EF55CE1F");
		//定义标签
		//SYM__AES_$00128//SYM__AES_$00192//SYM__AES_$00256//SYM__3DES_$00128//SYM__3DES_$00192//SYM__3DES_$001s92
		String labelFlag="SYM__AES_$00128";

		//给出算法
		/*
		 *AES支持ECB/OFB/CBC/CFB/GCM;
		 *3DES支持 ECB/CBC
		 *SM4支持;支持ECB/CBC
		 */
		String alg="AES";

		//定义原文的长度 128/192/256;
		int plainLen=128;

		//声明 rsa 模式
		String rsaMode="AES/ECB/NOPADDING";
		
		//导出密钥
		ImportKey.importKey( labelFlag, alg,  keyCode_128);

		//获取对称密钥
		GetKey.getKey( labelFlag);

		//对称密钥加解密

		// 加密,把加密后的数据存在数组里
		byte[] encdata=Encrypt.encrypt(labelFlag, plainLen, rsaMode);
		//解密 
		Decrypt.decrypt(labelFlag, plainLen, rsaMode, encdata);


		//加解密GCM模式
		KeyEncDecGCM.keyEncDecGCM( labelFlag,  plainLen,false);

		//删除对称的密钥
		DelKey.delKey(labelFlag);
	}
}
