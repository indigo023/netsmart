package hdgjj.webservice;

import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import systemconfig.systemConfigMgr;
import util.BusinessUtil;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings({"unchecked","rawtypes"})
public class UploadCmbFileServiceImpl implements UploadCmbFileService {
	
	static final Logger logger = Logger.getLogger(UploadCmbFileServiceImpl.class.getName());
	
	@Override
	public String uploadCmbFile(String field01,String businessCode, String zipFileBase64) {
		logger.info("请求参数-----field01:::"+field01+"---businessCode:::"+businessCode+"---zipFileBase64:::"+zipFileBase64.length());
		Map resultMap = new HashMap();
		if (BasicStringUtil.isNotNullString(field01,businessCode)) 
		{
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr(UploadCmbFileServiceImpl.class.getName());
			boolean bRet = false;
			String ajType = null;
			Map docMap = new HashMap();
			docMap.put("BUSINESS_CODE", businessCode);
			if (BusinessUtil.getAjTypeByBusiness(docMap))
			{
				ajType = (String)docMap.get("AJ_TYPE");
				//根据AJ_TYPE和FIELD01确定AJ_CODE
				String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='"+field01+"' AND AJ_TYPE='"+ajType+"'");
				logger.info("ajCode:"+ajCode);
				if (BasicStringUtil.isNotNullString(ajCode)) 
				{
					docClient client = getDocClient();
					if (client != null)
					{
						client.deleteMultDocument(ajCode);
						logger.info("删除后"+ajCode+"重新创建");
						client.disConnectServer();
						doCreate(zipFileBase64,docMap,dbTran,resultMap);
					}
					else
					{
						logger.info("文档服务器连接失败");
						//return null;
						resultMap.put("code", "0");
						resultMap.put("message","1005--文档服务器连接失败");
					}
				}
				else
				{
					doCreate(zipFileBase64,docMap,dbTran,resultMap);
				}
			}
			else 
			{
				resultMap.put("code", "0");
				resultMap.put("message","1001--档案系统中找不到该类型");
				logger.info("1001--档案系统中找不到该类型");
				
			}
		}
		else {
			resultMap.put("code", "0");
			resultMap.put("message", "1000--参数错误");
			logger.info("1000--参数错误");
			
		}
		//创建xml元素节点
		Element root = DocumentHelper.createElement("root");
		//在root节点下添加元素标签，在标签里面赋值
		root.addElement("code").addText((String) resultMap.get("code"));
		root.addElement("msg").addText((String) resultMap.get("message"));

		Document document = DocumentHelper.createDocument(root);

		System.out.println("返回报文=" + document.asXML());
		return document.asXML();
	}
	
	private void doCreate(String zipFileBase64, Map docMap, DBExecuteTranMgr dbTran, Map resultMap) {
		// TODO Auto-generated method stub
		if (BasicStringUtil.isNotNullString(zipFileBase64)) 
		{
			//根据Base64参数解析出创建案卷所需信息
			if (CreateAjxxJnxxUtil.appendZipBase64(zipFileBase64,docMap,dbTran,resultMap)) 
			{
				resultMap.put("code", "1");
				resultMap.put("message", "操作成功");
				logger.info("操作成功");
				
			
			}

		}
		else
		{
			resultMap.put("code", "0");
			resultMap.put("message", "1002--参数Base64为空");
			logger.info("1002--参数Base64为空");
		
		}
	}

	public static docClient getDocClient() {
		docClient docClient = new docClient();
		String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

		return docClient.connectServer(ip, port, "libo", "888888") ? docClient : null;
	}

}
