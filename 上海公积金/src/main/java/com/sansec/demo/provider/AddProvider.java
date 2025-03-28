package com.sansec.demo.provider;

import java.security.Security;

import com.sansec.jce.provider.SwxaProvider;

public class AddProvider {
	//JAVA支持静态和动态加载SwxaJCE的方式，二者选其一即可。
	
	//方式1、静态加载
	//该方式是通过修改JAVA_HOME\jre\lib\security目录下的java.security文件实现，在providers列表下面增加一行security.provider.n=com.sansec.jce.provider.SwxaProvider,n从1开始，1是最优先,建议放到最后一个
	
	
	
	//方式2、动态加载，是通过代码实现，示例代码如下
	public static void main(String[] args) {
		//动态加载SwxaJCE

		if(Security.getProvider("SwxaJCE") == null){
			Security.addProvider(new SwxaProvider());
		}
	}
}
