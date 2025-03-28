package com.sansec.demo.RSA;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

//RSA外部密钥对产生
public class GenerateExternalKeypair {

	public static KeyPair getKeyPair(int keylength){

		KeyPair kp = null;
		try {
			//密钥生成器对象实例化
			KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA", "SwxaJCE");

			//初始化密钥对生成
			kpg.initialize(keylength);

			//生成外部密钥
			kp = kpg.genKeyPair();

			//判断密钥是否生成成功
			if (kp == null) {
				System.out.println("生成密钥失败");
			} else {
				System.out.println("生成密钥成功");
			}
		} catch (Exception e) {
			//打印错误信息
			System.out.println(e.getMessage());
		}
		//返回密钥对对象
		return kp;
	}

}
