package com.sansec.demo.Symmertry;

import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import javax.crypto.KeyGenerator;

//产生外部对称密钥
public class GenerateExternalKey {

	/**
	 * @param alg     生成外部密钥所用的算法
	 * @param keySize 密钥的长度
	 * @return
	 */
	public static Key genExtKey(String alg, int keySize) {
		KeyGenerator keyGenerator = null;
		Key key = null;
		try {
			// 密钥生成器对象实例化
			keyGenerator = KeyGenerator.getInstance(alg, "SwxaJCE");

			// 初始化密钥对生成器
			keyGenerator.init(keySize);

			// 生成指定长度的密钥
			key = keyGenerator.generateKey();

			// 判断密钥是否生成成功
			if (key == null) {
				System.out.println("生成密钥失败.");
			} else {
				// 生成密钥成功。
				System.out.println("生成密钥成功.");
				System.out.println("密钥：\n" + key.toString());
			}
		} catch (NoSuchAlgorithmException e) {
			// 该异常为找不到传入的算法，通过e.getMessage()可获取异常信息
			e.printStackTrace();
		} catch (NoSuchProviderException e) {
			// 该异常为找不到传入的提供者，通过e.getMessage()可获取异常信息
			System.out.println("No Such Provider:" + e.getMessage());
		}

		return key;
	}
}
