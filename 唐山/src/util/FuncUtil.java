package util;

import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

public class FuncUtil
{
	private final static Logger log = Logger.getLogger("util.FuncUtil");
	

	 
	 //上传文件
	 public static boolean appendAjxxFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath)
	{
		boolean bRet = false;

		docClient client = FuncUtil.getDocClient();

		if (client != null)
		{
			log.info("文档服务连接成功");

			String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
			if (BasicStringUtil.isNotNullString(existData))
			{
				// 设置工作路径。即指定待上传图片/文件所在的路径。
				client.setLocalDirectory(localPath);
				log.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
				if (client.openDocument(ajCode, jnxxNo, 1))
				{
					client.setFileDescUTF(fileDesc);
					System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
					if (client.appendFile(fileName))
					{
						System.out.println(fileName + "上传成功");
						bRet = true;
					} else
					{
						log.info("文件上传失败了："+client.getMessage());
					}
				} else
				{
					log.info("打开案卷失败!" + client.getMessage());
				}
			} else
			{
				System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
			}
			client.closeDocument();
			client.disConnectServer();
		} else
		{
			log.info("文档服务连接失败了。。。。");
		}

		return bRet;
	}




	 public static boolean appendAjxxAndCleanFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath)
		{
			boolean bRet = false;

			docClient client = FuncUtil.getDocClient();

			if (client != null)
			{
				log.info("文档服务连接成功");

				String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
				if (BasicStringUtil.isNotNullString(existData))
				{
					if(client.cleanDocument(ajCode,jnxxNo))
					{
						// 设置工作路径。即指定待上传图片/文件所在的路径。
						client.setLocalDirectory(localPath);
						log.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
						if (client.openDocument(ajCode, jnxxNo, 1))
						{
							client.setFileDescUTF(fileDesc);
							System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
							if (client.appendFile(fileName))
							{
								System.out.println(fileName + "上传成功");
								bRet = true;
							} else
							{
								log.info("文件上传失败了："+client.getMessage());
							}
						} else
						{
							log.info("打开案卷失败!" + client.getMessage());
						}
					}
					else
					{
						log.info("删除旧文件失败了："+client.getMessage());
					}


				} else
				{
					System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
				}
				client.closeDocument();
				client.disConnectServer();
			} else
			{
				log.info("文档服务连接失败了。。。。");
			}

			return bRet;
		}


	 //获取文档服务
	 public static docClient getDocClient()
	{
		docClient client = new docClient();

		String ip = docServerConfig.getConfigString("svrAddr");
		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

//		String ip = docServerConfig.getConfigString("proxy.svrAddr");
//
//		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("proxy.svrPort"));

		return client.connectServer(ip, port, "libo", "8080") ? client : null;
	}


 
	
}
