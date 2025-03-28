package com.sansec.demo.Hash;

import java.security.MessageDigest;

import com.sansec.demo.util.PrintUtil;

//摘要运算示例
public class TestHash {
	public static void main(String[] args) throws Exception {
		//Hash运算支持的算法：SM3WithoutID/SM3/SHA1/SHA256/SHA384/SHA512 
		String alg="SM3WithoutID";

		//定义摘要类对象
		MessageDigest messageDigest = MessageDigest.getInstance(alg, "SwxaJCE");

		//做摘要运算的数据，这里以"helloworld"为例，实际业务中应该是业务报文，或其他待加密的数据
		String data="helloworld";

		//更新做摘要运算的数据
		messageDigest.update(data.getBytes());

		//声明一个byte类型的数组，用于存放做完摘要运算以后的数据
		byte[] out = messageDigest.digest();

		//打印摘要完的结果
		PrintUtil.printWithHex(out);

	} 
}
