package tangshan.utils;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import tangshan.webservice.reuseDzdaImplUtil;

public class FuncUtil
{
	
	
	public static  docClient getDocClient()
	{
		docClient client = new docClient();

		String ip = docServerConfig.getConfigString("svrAddr");
		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
		System.out.println("----ip:"+ip);
		System.out.println("----port:"+port);
		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}
	
	
	public static String getRootPath()
	{
		String classpath = reuseDzdaImplUtil.class.getClassLoader().getResource("/").getPath();
		return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
	}
	
}
