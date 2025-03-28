package com.sansec.demo.PFX;

import java.security.KeyPair;
import java.security.Security;

import com.sansec.jce.provider.SwxaProvider;

//pfx产生测试
public class PFXTest {
	public static void main(String[] args) throws Exception {
		Security.addProvider(new SwxaProvider());
		//产生pfx文件
		String alg="SM2";
		int keylength=256;
		String pfxPath="D:/PKCS12_SM2.pfx";
		String jksType="PKCS12";
		String password="66666666";
		String subjectDN="CN=test,C=CN";
		KeyPair keypair=com.sansec.demo.SM2.GenerateExternalKeypair.getKeyPair();
		GenPFX.genPfxCert(keypair,alg,keylength,subjectDN,password,pfxPath);
		//展示PFX
		ShowPFX.show(pfxPath,jksType,password);
	}
}
