package com.sansec.demo.JKS;

import java.security.Security;

import com.sansec.jce.provider.SwxaProvider;

//JKS产生示例
public class JKSTest {
	public static void main(String[] args) throws Exception {
		Security.addProvider(new SwxaProvider());
		//声明算法和密钥长度
		String alg="SM2";
		int keylength=256;
		String jksPath="D:/SWKS_SM2.jks";
		//jksType支持JKS和SWKS
		String jksType="JKS";
		String password="66666666";
		String alias="serverAlias";
		String subjectDN="CN=test,C=CN";
		GenKeyStore.genKeyStore(jksPath,  jksType,  password,  alias,  alg,  keylength, subjectDN);
		ShowJKS.showJKS(jksPath,jksType,password);
	}
}
