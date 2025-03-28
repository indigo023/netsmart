package com.sansec.demo.ECDSA;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

public class GenerateInternalKeypair {
	
	public static KeyPair getKeyPair(String alg,int keyIndex){
		KeyPair kp = null;
		try {
			KeyPairGenerator kpg = KeyPairGenerator.getInstance(alg, "SwxaJCE");
			kpg.initialize(keyIndex);
			kp = kpg.genKeyPair();
			if (kp == null) {
				System.out.println("根据索引构造KeyPair失败");
			} else {
				System.out.println("根据索引构造KeyPair成功");
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return kp;
	}	
}