package netsmart.controller.util;

import basic.*;
import cn.org.bjca.anysign.components.bean.message.ExternalAnyWriteInfo;
import cn.org.bjca.anysign.components.bean.message.ExternalEncryptPackageInfo;
import cn.org.bjca.anysign.components.bean.message.MessageBodyReference;
import cn.org.bjca.common.model.DocumentExtType;
import cn.org.bjca.common.model.GeneratePDFInfo;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import junit.framework.Assert;
import org.apache.log4j.Logger;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.xml.sax.InputSource;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.util.*;

public class DownloadFileUtil
{
	Logger logger = Logger.getLogger(getClass());

	public boolean appendFile(String ajCode, String jnxxNo, String filePath)
	{
		boolean flag = false;

		docClient client = getDocClient();
		if (client != null)
		{
			client.cleanDocument(ajCode, jnxxNo);

			if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE))
			{
				if (client.appendFile(filePath))
				{
					flag = true;
				}
				else
				{
					logger.info("文件上传失败！" + client.getMessage());
				}

				client.closeDocument();
			}
			else
			{
				logger.info("打开案卷目录失败！" + client.getMessage());
			}

			client.disConnectServer();
		}
		else
		{
			logger.info("文档服务器连接失败");
		}

		return flag;
	}

	public String baseToFile(String base64Content, String filePath)
	{
		BufferedInputStream bis = null;
		FileOutputStream fos = null;
		BufferedOutputStream bos = null;

		try
		{
			byte[] decode = Base64.getDecoder().decode(base64Content);

			ByteArrayInputStream byteInputStream = new ByteArrayInputStream(decode);
			bis = new BufferedInputStream(byteInputStream);
			File file = new File(filePath);
			File path = file.getParentFile();
			if (!path.exists())
			{
				path.mkdirs();
			}
			fos = new FileOutputStream(file);
			bos = new BufferedOutputStream(fos);

			byte[] buffer = new byte[1024];
			int length = bis.read(buffer);
			while (length != -1)
			{
				bos.write(buffer, 0, length);
				length = bis.read(buffer);
			}
			bos.flush();

			return filePath;
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			try
			{
				if (bis != null)
				{
					bis.close();
				}
				if (bos != null)
				{
					bos.close();
				}
				if (fos != null)
				{
					fos.close();
				}
			}
			catch (IOException e)
			{
				e.printStackTrace();
			}
		}

		return "";
	}

	public boolean downloadFile(String ajCode, String jnxxNo, String filePath, String fileName)
	{
		boolean bRet = false;

		docClient clientUtil = getDocClient();
		if (clientUtil == null)
		{
			logger.info("文档服务器连接失败");
			return false;
		}

		logger.info("临时存放文件夹:" + filePath);

		if (!BasicFileUtil.isExistFolder(filePath))
		{
			BasicFileUtil.makeDirectory(filePath);
		}

		clientUtil.setLocalDirectory(filePath);

		if (clientUtil.openDocument(ajCode, jnxxNo, 1))
		{
			if (clientUtil.loadFile(1, fileName))
			{
				logger.info("下载成功！");
				bRet = true;
			}
			else
			{
				logger.info("下载失败！" + clientUtil.getMessage());
			}

			clientUtil.closeDocument();
		}

		clientUtil.disConnectServer();

		return bRet;
	}

	public String getBaseFromFile(String filePath)
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		FileInputStream fin = null;
		try
		{
			fin = new FileInputStream(filePath);
			int read;
			byte[] bytes = new byte[1024];
			while ((read = fin.read(bytes)) > 0)
			{
				out.write(bytes, 0, read);
			}

			bytes = out.toByteArray();
			fin.close();
			out.close();

			return Base64.getEncoder().encodeToString(bytes);
		}
		catch (FileNotFoundException e)
		{
			e.printStackTrace();
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}

		finally
		{
			try
			{
				if (fin != null)
				{
					fin.close();
				}
				if (out != null)
				{
					out.close();
				}
			}
			catch (IOException e)
			{
				e.printStackTrace();
			}
		}

		return null;
	}

	public byte[] getBytesByFile(File file)
	{
		FileInputStream fis = null;
		ByteArrayOutputStream bos = new ByteArrayOutputStream(1000);
		try
		{
			fis = new FileInputStream(file);
			byte[] b = new byte[1000];
			int n;
			while ((n = fis.read(b)) != -1)
			{
				bos.write(b, 0, n);
			}
			byte[] data = bos.toByteArray();
			return data;
		}
		catch (Exception e)
		{
			logger.error("将文件转换成Byte数组失败");
		}

		finally
		{
			if (fis != null)
			{
				try
				{
					fis.close();
				}
				catch (IOException e)
				{
					e.printStackTrace();
				}
			}

			try
			{
				bos.close();
			}
			catch (IOException e)
			{
				e.printStackTrace();
			}
		}
		return null;
	}

	public docClient getDocClient()
	{
		docClient client = new docClient();
		String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

		return (client.connectServer(ip, port, "libo", "888888") == true) ? client : null;
	}

	public boolean getnewPosition(Map oldPosiMap,int signedCount,String nextWidth)
	{
		boolean bRet = false;

		String nextX = nextWidth;

		String signLeft = (String)oldPosiMap.get("Sign_Left");
		String signBottom = (String)oldPosiMap.get("Sign_Bottom");
		String signRight = (String)oldPosiMap.get("Sign_Right");
		String signTop = (String)oldPosiMap.get("Sign_Top");
		String pdfPage = (String)oldPosiMap.get("Pdfpage");

		String signStr ="";

		if(BasicStringUtil.isNotNullString(signLeft,signBottom,signRight,signTop))
		{
			String newSignLeft = signLeft + "+" + String.valueOf(signedCount)+ "*(" + nextX +  "+" +"(" + signRight + "-" + signLeft + "))";
			String newSignRight = signRight + "+" + String.valueOf(signedCount)+ "*(" + nextX +  "+" +"(" + signRight + "-" + signLeft + "))";

			System.out.println("newSignLeft:"+newSignLeft);
			System.out.println("newSignRight:"+newSignRight);

			newSignLeft = BasicStringCalUtil.computeString(newSignLeft);
			newSignRight = BasicStringCalUtil.computeString(newSignRight);

			System.out.println("newSignLeft:"+newSignLeft);
			System.out.println("newSignRight:"+newSignRight);

			signStr = "Sign_Left="+newSignLeft+";Sign_Bottom="+signBottom+";Sign_Right="+newSignRight+";Sign_Top="+signTop+";Pdfpage="+pdfPage;

			if(BasicStringUtil.isNotNullString(signStr))
			{
				oldPosiMap.put("signStr", signStr);

				bRet = true;
			}
		}

		return bRet;
	}

	public boolean getnewPositionByKw(Map oldPosiMap, int signedCount, String nextWidth)
	{
		boolean bRet = false;
		//Keyword=人;KeywordIndex=1;XOffset=0;YOffset=0;Width=0;Height=0
		String Keyword = (String) oldPosiMap.get("Keyword");
		String KeywordIndex = (String) oldPosiMap.get("KeywordIndex");
		String XOffset = (String) oldPosiMap.get("XOffset");
		String YOffset = (String) oldPosiMap.get("YOffset");
		String Width = (String) oldPosiMap.get("Width");
		String Height = (String) oldPosiMap.get("Height");

		String signStr = "";

		if (BasicStringUtil.isNotNullString(KeywordIndex, XOffset, YOffset, Width, Height))
		{
			String newSignLeft = XOffset + "+" + String.valueOf(signedCount) + "*(" + nextWidth + "+" + "(" + XOffset + "+" + Width + "))";

			logger.info("newSignLeft:" + newSignLeft);

			newSignLeft = BasicStringCalUtil.computeString(newSignLeft);

			logger.info("newSignLeft:" + newSignLeft);

			signStr = "Keyword=" + Keyword + ";KeywordIndex=" + KeywordIndex + ";XOffset=" + newSignLeft + ";YOffset=" + YOffset + ";Width=" + Width + ";Height=" + Height;

			if (BasicStringUtil.isNotNullString(signStr))
			{
				oldPosiMap.put("signStr", signStr);
				bRet = true;
			}
		}

		return bRet;
	}

	public String getRootPath()
	{
		String classPath = DownloadFileUtil.class.getClassLoader().getResource("/").getPath();
		return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));
	}

	public boolean getSignPosition(Map uuidMap, String ajCode, String jnxxNo)
	{
		boolean bRet = false;

		String relationName = (String) uuidMap.get("RELATION_NAME");

		System.out.println("rsmemory.json.bjca.GetSignPdfAction.getSignPosition.relationName:" + relationName);

		String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND SIGN_FLAG=1 AND RELATION_NAME='" + relationName + "'";

		// 通过身份编码得出签名顺序
		String getSql = "SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='" + relationName + "' AND SIGN_PDF_ID='" + jnxxNo + "'";

		String posiSql = "SELECT SIGN_POSITION,IMAGE_HEIGHT_WIDTH,PAGE_NUMBER,NEXT_WIDTH FROM COMBINE_PERSON_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER={:ITEM_ORDER}";

		Map relationMap = DBExecuteMgr.getSelectSQLFieldMap(BasicParamString.getParseString(getSql, uuidMap));
		System.out.println("relationMap:" + relationMap.toString());

		if (relationMap.size() > 0)
		{
			Map signedPersonMap = DBExecuteMgr.getSelectSQLFieldMap(BasicParamString.getParseString(posiSql, relationMap));

			if (signedPersonMap.size() > 0)
			{
				String posiStr = (String) signedPersonMap.get("SIGN_POSITION");
				String nextWidth = (String) signedPersonMap.get("NEXT_WIDTH");

				int signedCount = DBExecuteMgr.getRowCount(BasicParamString.getParseString(selSql, relationMap));

				Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);

				if (oldPosiMap.size() > 0)
				{
					if (getnewPosition(oldPosiMap, signedCount, nextWidth))
					{
						uuidMap.put("signStr", oldPosiMap.get("signStr"));
						uuidMap.putAll(signedPersonMap);
						bRet = true;
					}
				}
			}
		}

		return bRet;
	}

	public boolean getSignPositionByKw(Map uuidMap, String ajCode, String jnxxNo)
	{
		boolean bRet = false;

		String relationName = (String) uuidMap.get("RELATION_NAME");

		logger.info("rsmemory.json.bjca.GetSignPdfAction.getSignPositionByKw.relationName:" + relationName);

		String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " " +
				"AND SIGN_FLAG=1 AND RELATION_NAME='" + relationName + "'";
		logger.info("99999999999999999999999999999" + selSql);

		String getSql = "SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='{:RELATION_NAME}' AND SIGN_PDF_ID='" + jnxxNo + "'";

		String posiSql = "SELECT SIGN_POSITION,NEXT_WIDTH FROM COMBINE_KW_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER={:ITEM_ORDER}";

		Map relationMap = DBExecuteMgr.getSelectSQLFieldMap(BasicParamString.getParseString(getSql, uuidMap));
		logger.info("relationMap:" + relationMap.toString());

		if (relationMap.size() > 0)
		{
			Map signedPersonMap = DBExecuteMgr.getSelectSQLFieldMap(BasicParamString.getParseString(posiSql, relationMap));

			if (signedPersonMap.size() > 0)
			{
				String posiStr = (String) signedPersonMap.get("SIGN_POSITION");
				String nextWidth = (String) signedPersonMap.get("NEXT_WIDTH");

				int signedCount = DBExecuteMgr.getRowCount(BasicParamString.getParseString(selSql, relationMap));
				logger.info("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&" + signedCount);
				Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);

				if (oldPosiMap.size() > 0)
				{
					if (getnewPositionByKw(oldPosiMap, signedCount, nextWidth))
					{
						uuidMap.put("signStr", oldPosiMap.get("signStr"));
						uuidMap.putAll(signedPersonMap);
						bRet = true;
					}
				}
			}
		}

		return bRet;
	}


	public boolean signPdf(DBExecuteTranMgr dbTranMgr, String filePath, String signFilePath, String jnxxNo)
	{
		String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
		String port = systemConfigMgr.getConfigString("ca.pdfSignport");
		String ruleNum = dbTranMgr.getFirstSQLFieldValue("SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
		logger.info("签章规则编号:" + ruleNum + "SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
		try
		{
			AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
			byte[] pdfBty = ClientUtil.readFileToByteArray(new File(filePath));
			// pdf 字节数组
			ChannelMessage message = anySignClientTool.pdfSign(ruleNum, pdfBty);
			logger.info("状态码： " + message.getStatusCode());
			logger.info("状态信息： " + message.getStatusInfo());
			if ("200".equals(message.getStatusCode()))
			{
				ClientUtil.writeByteArrayToFile(new File(signFilePath), message.getBody());
				return true;
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return false;
	}

	//签字
	public boolean signPdf(String secretFilePath, String oldPdfPath, String newPdfPath)
	{
		boolean bRet = false;

		System.out.println("加密包文件:" + secretFilePath);
		System.out.println("源PDF文件:" + oldPdfPath);
		System.out.println("新PDF文件:" + newPdfPath);
		ChannelMessage message = null;
		try
		{
			String add = systemConfigMgr.getConfigString("ca.address");
			String port = systemConfigMgr.getConfigString("ca.port");
			String Channel = systemConfigMgr.getConfigString("ca.Channel");//签字渠道号
			System.out.println("add:" + add + "    port:" + port + "   Channel:" + Channel);
			AnySignClientTool anySignClientTool = new AnySignClientTool(add, Integer.valueOf(port));
			List<ExternalAnyWriteInfo> externalAnyWriteInfoList = new ArrayList<ExternalAnyWriteInfo>();

			byte[] encDataBty = ClientUtil.readFileToByteArray(new File(secretFilePath));// 加密包字节数组
			ExternalAnyWriteInfo externalAnyWriteInfo = null;
			externalAnyWriteInfo = new ExternalAnyWriteInfo();
			externalAnyWriteInfo.setChannel(Channel);

			ExternalEncryptPackageInfo encryptPackageInfo = new ExternalEncryptPackageInfo(encDataBty);

			byte[] pdfBty = ClientUtil.readFileToByteArray(new File(oldPdfPath));
			List<GeneratePDFInfo> generatePDFInfoList = new ArrayList<GeneratePDFInfo>();
			GeneratePDFInfo generatePDFInfo1 = new GeneratePDFInfo();
			generatePDFInfo1.setDocContent(pdfBty);
			generatePDFInfo1.setDocumentExtType(DocumentExtType.PDF);
			generatePDFInfoList.add(generatePDFInfo1);

			List<ExternalEncryptPackageInfo> encryptPackageInfoList = new ArrayList<ExternalEncryptPackageInfo>();
			encryptPackageInfoList.add(encryptPackageInfo);
			externalAnyWriteInfo.setEncryptPackageInfoList(encryptPackageInfoList);
			externalAnyWriteInfo.setGeneratePDFInfoList(generatePDFInfoList);
			externalAnyWriteInfoList.add(externalAnyWriteInfo);

			long begin = System.currentTimeMillis();
			message = anySignClientTool.anyWritePDFSignFacade(externalAnyWriteInfoList);

			long end = System.currentTimeMillis();
			System.out.println("********************运行时间:" + (end - begin) / 1000f + "s");
			System.out.println("状态码：" + message.getStatusCode());
			System.out.println("状态信息：" + message.getStatusInfo());
			Assert.assertEquals("200", message.getStatusCode());
			if ("200".equals(message.getStatusCode()))
			{
				System.out.println("成功,PDF保存路径:" + newPdfPath);
				List<MessageBodyReference> messageBodyReferenceList = message.getMessageBodyReferenceList();
				MessageBodyReference messageBodyReference = null;
				for (int i = 0; i < messageBodyReferenceList.size(); i++)
				{
					messageBodyReference = messageBodyReferenceList.get(i);
					ClientUtil.writeByteArrayToFile(new File(newPdfPath), messageBodyReference.getFileBty());
				}

				bRet = true;
			}
			else
			{
				return false;
			}
		}
		catch (Exception ex)
		{
			System.out.println(message.getStatusInfo());
			logger.error("电子签名有误!");
			bRet = false;
		}

		return bRet;
	}

	public HashMap<String, String> srcDataConvert(String srcData)
	{
		srcData = srcData.replaceAll(" ", "+");
		HashMap<String, String> map = new HashMap<String, String>();

		byte[] buffer = Base64.getDecoder().decode(srcData);
		try
		{
			String reqInfo = new String(buffer, "utf-8");
			StringReader reader = new StringReader(reqInfo);
			InputSource source = new InputSource(reader);
			SAXBuilder sax = new SAXBuilder();
			Document doc = sax.build(source);
			Element root = doc.getRootElement();
			List<Element> list = root.getChildren();
			for (Element ele : list)
			{
				map.put(ele.getName(), ele.getText());
			}
		}
		catch (UnsupportedEncodingException e)
		{
			logger.error(e.getMessage(), e);
		}
		catch (JDOMException e)
		{
			logger.error(e.getMessage(), e);
		}
		catch (IOException e)
		{
			logger.error(e.getMessage(), e);
		}

		return map;
	}

	public boolean certPdf(DBExecuteTranMgr dbTranMgr, String pdfFile, String signFilePath, String ajCode)
	{
		boolean bRet = false;
		logger.info("pdfFile:"+pdfFile);
		logger.info("signFilePath:"+signFilePath);
		String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
		String port = systemConfigMgr.getConfigString("ca.pdfSignport");
		//    String selectCertNoSql = "SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfTmpJnxxNo;
		//    String certSN = dbTran.getFirstSQLFieldValue(selectCertNoSql);
		//String certSN = systemConfigMgr.getConfigString("ca.certSN");
		String certSN = dbTranMgr.getFirstSQLFieldValue("SELECT QZGZ FROM BASIC_BRANCH_INFO WHERE BRANCH_CODE = (SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"+ajCode+"')");
		logger.info("certSN:"+certSN);
		if (BasicStringUtil.isNullString(address,port,certSN))
		{
			logger.info("签章服务器信息未配置");
			return bRet;
		}
		try
		{
			AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
			String[] split = certSN.split(",");
			for (int i = 0; i < split.length; i++)
			{
				byte[] pdfBty = ClientUtil.readFileToByteArray(new File(pdfFile));

				logger.info("签章规则编号:" + split[i]);
				ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

				logger.info("签章状态码：" + pdfSign.getStatusCode());
				logger.info("签章状态信息：" + pdfSign.getStatusInfo());

				System.out.println("签章状态码：" + pdfSign.getStatusCode());
				System.out.println("签章状态信息：" + pdfSign.getStatusInfo());

				if ("200".equals(pdfSign.getStatusCode()))
				{
					ClientUtil.writeByteArrayToFile(new File(signFilePath), pdfSign.getBody());
					bRet = true;
				}
				else
				{
					bRet = false;
					break;
				}
			}

		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return bRet;
	}
}