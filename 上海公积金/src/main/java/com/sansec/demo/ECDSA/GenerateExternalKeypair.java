package com.sansec.demo.ECDSA;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

import com.sansec.jcajce.provider.asymmetric.ec.SwECGenParameterSpec;
public class GenerateExternalKeypair {
	
	public static KeyPair getKeyPair(String alg,String keysize){
		KeyPair kp = null;
		try {
			KeyPairGenerator kpg = KeyPairGenerator.getInstance(alg, "SwxaJCE");
			kpg.initialize(new SwECGenParameterSpec(keysize));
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