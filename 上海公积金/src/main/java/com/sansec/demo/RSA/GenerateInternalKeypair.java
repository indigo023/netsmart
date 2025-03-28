package com.sansec.demo.RSA;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

//使用索引号码进行RSA密钥构造
public class GenerateInternalKeypair {
	/**
	 * @param keyIndex 密钥索引
	 * @return
	 */
	public static KeyPair getKeyPair(int keyIndex){
		KeyPair kp = null;
		try {
			//密钥生成器对象实例化
			KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA", "SwxaJCE");
			
			//内部密钥的写法:索引号<<16
			//指定的RSA密钥索引，在实际应用中，要根据设计进行索引的指定
			//索引的使用前提条件，是设备中已预先产生了指定索引位置的密钥
			kpg.initialize(keyIndex << 16);

			//密钥对构造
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
