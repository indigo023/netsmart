package com.sansec.demo.Random;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import com.sansec.demo.util.PrintUtil;

//产生随机数示例
public class TestRandom {
	public static void main(String[] args) throws NoSuchAlgorithmException, NoSuchProviderException, IOException {
		//可产生任意长度的随机数，在此以1024为例
		int randomlength=1024;
		
	    System.out.println("生成长度为："+randomlength+"的随机数");
		
		SecureRandom random = SecureRandom.getInstance("RND", "SwxaJCE");
		byte[] randomData = random.generateSeed(randomlength);
		System.out.println("随机数：\n"+ PrintUtil.toHexString(randomData));
	}
}
