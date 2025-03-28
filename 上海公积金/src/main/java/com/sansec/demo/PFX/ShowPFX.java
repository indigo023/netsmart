package com.sansec.demo.PFX;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.Security;
import java.security.cert.Certificate;
import java.util.Enumeration;

import com.sansec.devicev4.util.PrintUtil;
import com.sansec.jcajce.provider.asymmetric.rsa.JCERSAPrivateCrtKey;
import com.sansec.jcajce.provider.asymmetric.rsa.JCERSAPublicKey;
import com.sansec.jcajce.provider.asymmetric.sm2.JCESM2PrivateKey;
import com.sansec.jcajce.provider.asymmetric.sm2.JCESM2PublicKey;
import com.sansec.jce.provider.SwxaProvider;

public class ShowPFX {
	/**
	 * @param path   PFX的存放路径
	 * @param jksType jks的类型（pfx）
	 * @param password  密码
	 */
	public static void show(String path, String jksType, String password) {

		Security.addProvider(new SwxaProvider());
		String provider = "SwxaJCE";

		StringBuffer buffer = new StringBuffer();
		buffer.append(path);
		buffer.append(":\n");
		try {
			FileInputStream in = new FileInputStream(path);

			KeyStore store = KeyStore.getInstance(jksType, provider);
			store.load(in, password.toCharArray());
			System.out.println(store.size());
			String alias = null;
			for (Enumeration<String> e = store.aliases(); e.hasMoreElements(); ) {
				alias = e.nextElement();
				Certificate certificates = store.getCertificate(alias);

				if (certificates.getPublicKey() instanceof JCESM2PublicKey) {
					JCESM2PublicKey publicKey = (JCESM2PublicKey) certificates.getPublicKey();
					System.out.println("公钥：");
					System.out.println(PrintUtil.toHexString(publicKey.getW().getAffineX().toByteArray()));
					System.out.println(PrintUtil.toHexString(publicKey.getW().getAffineY().toByteArray()));

					JCESM2PrivateKey privateKey = (JCESM2PrivateKey) store.getKey(alias, password.toCharArray());
					System.out.println("私钥：");
					System.out.println(PrintUtil.toHexString(privateKey.getX().toByteArray()));
					System.out.println(PrintUtil.toHexString(privateKey.getY().toByteArray()));
					System.out.println(PrintUtil.toHexString(privateKey.getS().toByteArray()));

				} else if (certificates.getPublicKey() instanceof JCERSAPublicKey) {
					JCERSAPublicKey publicKey = (JCERSAPublicKey) certificates.getPublicKey();
					System.out.println("公钥：");
					System.out.println(PrintUtil.toHexString(publicKey.getModulus().toByteArray()));
					System.out.println(PrintUtil.toHexString(publicKey.getPublicExponent().toByteArray()));

					JCERSAPrivateCrtKey privateKey = (JCERSAPrivateCrtKey) store.getKey(alias, password.toCharArray());
					if (privateKey != null) {
						System.out.println("私钥：");
						System.out.println(PrintUtil.toHexString(privateKey.getPrivateExponent().toByteArray()));
					}
				}

				buffer.append("alias:" + alias + "\n" + certificates);
				buffer.append("\n");
			}
			in.close();
		} catch (Exception e) {
			buffer.append(e.getMessage());
			buffer.append("\n");
		}

		System.out.println(buffer.toString());
	}
}
