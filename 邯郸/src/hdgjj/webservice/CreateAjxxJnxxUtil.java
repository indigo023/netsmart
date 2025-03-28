package hdgjj.webservice;

import basic.*;
import com.itextpdf.text.pdf.codec.Base64;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.javaclient.docClient;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import systemconfig.systemConfigMgr;
import util.BusinessUtil;
import util.ZipUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateAjxxJnxxUtil {
	private static String zipPath = null;
	private static String destDir = null;

	public static boolean appendZipBase64(String zipFileBase64, Map docMap, DBExecuteTranMgr dbTran, Map resultMap) {
		boolean bRet = false;
		byte[] fileSource = Base64.decode(zipFileBase64);
		zipPath = BusinessUtil.uploadFile(fileSource);
		System.out.println("zipPath:"+zipPath);
		if (BasicStringUtil.isNotNullString(zipPath)) 
		{
			destDir = BasicStringUtil.cutRightString(zipPath, ".zip".length());
			BasicFileUtil.makeDirectory(destDir);
			System.out.println("zipPath:" + zipPath + " destDir:" + destDir);
			if (BasicFileUtil.isExistFile(zipPath))
			{
				ZipUtil zip = new ZipUtil();
				String code = "GBK";
				if (zip.unZip(zipPath, destDir, code)) 
				{
					System.out.println("文件解压成功");
					
					
					Map xmlMap  = getDataFromXml(BasicFileUtil.readFileString(BasicFileUtil.getMakeFilePath(destDir, "FLZLGD.xml"), "UTF-8"),resultMap);
				
					if ((xmlMap != null) && (xmlMap.size())>0)
					{
						System.out.println("xmlMap:"+xmlMap);
						if (dbTran.beginTran("CreateAjxxJnxx")) 
						{
							if (createAjxx(dbTran,xmlMap,docMap)) 
							{
								if (createJnxx(dbTran,xmlMap,docMap)) 
								{
									bRet = true;
								}
								else
								{
									resultMap.put("code", "0");
									resultMap.put("message","目录信息创建失败");
									System.out.println("目录信息创建失败");
								}
							}
							else 
							{
								resultMap.put("code", "0");
								resultMap.put("message","添加案卷创建失败");
								System.out.println("添加案卷创建失败");
							}
						}
						if (bRet)
						{
							dbTran.commitTran();
							System.out.println("案卷目录创建成功");
							if (appendFile(dbTran,docMap,destDir,resultMap,xmlMap)) 
							{
								
							}
							else
							{
								resultMap.put("code", "0");
								resultMap.put("message","文件上传失败！");
								System.out.println("添加文件失败");
							}
						}
						else
						{
							dbTran.roolbackTran();
							System.out.println("案卷目录创建失败--");

						}
					}
					else
					{
						resultMap.put("code", "0");
						resultMap.put("message","XML格式不正确！请检查原因！");
						System.out.println("XML格式不正确！请检查原因！");
						bRet = false;
					}
				}
				else
				{
					resultMap.put("code", "0");
					resultMap.put("message","压缩文件解压失败");
					System.out.println("压缩文件解压失败");
					bRet = false;
				}
			}
			else 
			{
				resultMap.put("code", "0");
				resultMap.put("message","压缩文件临时路径下存在文件");
				System.out.println("压缩文件临时路径下存在文件");
				bRet = false;
			}
		}
		else 
		{
			resultMap.put("code", "0");
			resultMap.put("message","压缩文件临时路径为空");
			System.out.println("压缩文件临时路径为空");
			bRet = false;
		}
		return bRet;
	}

	private static boolean appendFile(DBExecuteTranMgr dbTran, Map docMap, String destDir, Map resultMap, Map xmlMap) {
		boolean bRet = false;
		docClient client = getDocClient();
		System.out.println("=================>进入appendFile");
		if (client != null) 
		{
			String jnxxno = "";
			String flzlno = "";
			String fileCount = "";

			String filemc = "";
			Map fileMap = null;
			Map flzlGDMap = (Map) xmlMap.get("flzlGD");

			Object object = ((Map) flzlGDMap.get("flzl")).get("jnxxno");
			String ajcode =(String) docMap.get("AJ_CODE");
			if (object instanceof List) 
			{
				List fileList = null;
				doJnxxNoList(object,flzlno,ajcode,destDir,client,fileCount,fileList,filemc,fileMap,bRet);
				bRet = true;
			}
			else if (object instanceof Map)
			{
				Map fileMap1 = null;
				doJnxxNoMap(object,flzlno,ajcode,destDir,client,fileCount,fileMap1,filemc,fileMap,bRet);
				bRet = true;
			}

		}
		else
		{
			resultMap.put("code", "0");
			resultMap.put("message","连接文档服务器失败");
			System.out.println("连接文档服务器失败");
		}
		client.disConnectServer();
		return bRet;
	}


	private static void doJnxxNoMap(Object object, String flzlno, String ajcode, String destDir2, docClient client,
			String fileCount, Map fileMap1, String filemc, Map fileMap, boolean bRet) {
		System.out.println("=================>进入doJnxxNoMap");
		Map jnxxnoMap = (Map) object;
			flzlno = (String) ((Map) jnxxnoMap).get("jnxxnum");
			System.out.println("flzlno:"+flzlno);
			String aa = destDir.substring(destDir.lastIndexOf("\\")+1);
			System.out.println("aa:"+aa);
			//设置工作路径
			if (client.setLocalDirectory(BasicFileUtil.getMakeFilePath(destDir, flzlno))) 
			{
				System.out.println("设置工作路径成功");
				
				//更改文件夹名为ajcode
			
				if (client.openDocument(ajcode, flzlno, 1)) 
				{
					System.out.println("打开案卷目录成功");
					fileCount =  (String) ((Map) jnxxnoMap).get("filecount");
					System.out.println("fileCount==>"+fileCount);
					if (BasicNumberUtil.getNumber(fileCount)>1)
					{
						fileMap1 = (Map) ((Map) jnxxnoMap).get("file");
						System.out.println("fileMap1:===>"+fileMap1);
						for (int j = 0; j < fileMap1.size(); j++) 
						{
							fileMap = (Map) fileMap1.get(j);
							System.out.println(fileMap);
							filemc = (String) fileMap.get("filemc");
							client.setFileDesc(filemc);
							if (client.appendFile(filemc))
							{
								System.out.println("文件上传成功！");
								bRet = true;
							}
							else 
							{
								System.out.println("文件上传失败！"+client.getMessage());
								bRet = false;
								break;
							}
						}
					}
					else
					{
						fileMap = (Map) ((Map) ((Map) jnxxnoMap).get("file"));
						System.out.println("fileMap===>"+fileMap);
						filemc = (String) fileMap.get("filemc");

						client.setFileDesc(filemc);
						if (client.appendFile(filemc))
						{
							System.out.println("文件上传成功！");
							bRet = true;
						}
						else 
						{
							System.out.println("文件上传失败！"+client.getMessage());
							bRet = false;
							//break;
						}
					}
					client.closeDocument();
				}
				else
				{
					System.out.println("打开案卷目录失败"+client.getMessage());
				}
			}
			else
			{
				System.out.println("设置工作路径失败"+client.getMessage());
			}
	//	}
	
	
	}

	private static void doJnxxNoList(Object object, String flzlno, String ajcode, String destDir2, docClient client,
			String fileCount, List fileList, String filemc, Map fileMap, boolean bRet) {
		List jnxxnoList = (List) object;
		for (int i = 0; i < jnxxnoList.size(); i++) 
		{
			flzlno = (String) ((Map) jnxxnoList.get(i)).get("jnxxnum");
			System.out.println("flzlno:"+flzlno);
			String aa = destDir.substring(destDir.lastIndexOf("\\")+1);
			System.out.println("aa:"+aa);
			//设置工作路径
			if (client.setLocalDirectory(BasicFileUtil.getMakeFilePath(destDir, flzlno))) 
			{
				System.out.println("设置工作路径成功");
				
				//更改文件夹名为ajcode
			
				if (client.openDocument(ajcode, flzlno, 1)) 
				{
					System.out.println("打开案卷目录成功");
					fileCount =  (String) ((Map) jnxxnoList.get(i)).get("filecount");
					if (BasicNumberUtil.getNumber(fileCount)>1)
					{
						fileList = (List) ((Map) jnxxnoList.get(i)).get("file");
						for (int j = 0; j < fileList.size(); j++) 
						{
							fileMap = (Map) fileList.get(j);
							System.out.println(fileMap);
							filemc = (String) fileMap.get("filemc");
							client.setFileDesc(filemc);
							if (client.appendFile(filemc))
							{
								System.out.println("文件上传成功！");
								bRet = true;
							}
							else 
							{
								System.out.println("文件上传失败！"+client.getMessage());
								bRet = false;
								break;
							}
						}
					}
					else
					{
						fileMap = (Map) ((Map) ((Map) jnxxnoList.get(i)).get("file"));
						filemc = (String) fileMap.get("filemc");

						client.setFileDesc(filemc);
						if (client.appendFile(filemc))
						{
							System.out.println("文件上传成功！");
							bRet = true;
						}
						else 
						{
							System.out.println("文件上传失败！"+client.getMessage());
							bRet = false;
							break;
						}
					}
					client.closeDocument();
				}
				else
				{
					System.out.println("打开案卷目录失败"+client.getMessage());
				}
			}
			else
			{
				System.out.println("设置工作路径失败"+client.getMessage());
			}
		}
	
	}

	public static docClient getDocClient() {
		docClient docClient = new docClient();
		String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

		return docClient.connectServer(ip, port, "libo", "888888") ? docClient : null;
	}

	private static boolean createJnxx(DBExecuteTranMgr dbTran, Map xmlMap, Map docMap) {
		boolean bRet = false;
		String ajCode = (String)docMap.get("AJ_CODE");
		System.out.println("createJnxx==>ajCode"+ajCode);
		//最后需要替换
		String jnxxno = "";
		String insertJnxx = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
		String flzlno = "";
		String itemOrder = "";
		String jnxxTitle = "";
		Map flzlGDMap = (Map) xmlMap.get("flzlGD");

		Object flzl = ((Map) flzlGDMap.get("flzl")).get("jnxxno");
		if (flzl instanceof List) 
		{
			System.out.println("flzl是list");
			if (doJnxxList(flzl,jnxxTitle,jnxxno,itemOrder,docMap,bRet,dbTran,insertJnxx))
			{
				bRet=true;
			}
		}
		else if (flzl instanceof Map)
		{
			System.out.println("flzl是map");
			
			if (doJnxxMap(flzl,jnxxTitle,jnxxno,itemOrder,docMap,bRet,dbTran,insertJnxx))
			{
				bRet=true;
			}
		}
		return bRet;
	}

	private static boolean doJnxxMap(Object flzl, String jnxxTitle, String jnxxno, String itemOrder, Map docMap,
			boolean bRet, DBExecuteTranMgr dbTran, String insertJnxx) {
		boolean flag = false;
		Map flzlMap = (Map)flzl;
		
		System.out.println("flzlMap:"+flzlMap);
		
		for (int i = 0; i < flzlMap.size(); i++)
		{
			jnxxTitle = (String) ((Map) flzlMap).get("jnxxname");
			jnxxno=(String) ((Map) flzlMap).get("jnxxnum");
			if (BasicStringUtil.isNullString(itemOrder))
			{
				itemOrder = "1";
			}
			docMap.put("ITEM_ORDER", itemOrder);
			docMap.put("JNXX_NO", jnxxno);
			docMap.put("JNXX_TITLE", jnxxTitle);
			
			System.out.println("AJ_CODE:"+docMap.get("AJ_CODE"));
			
			if (BasicStringUtil.isNullString(dbTran.getFirstSQLFieldValue("SELECT * FROM  WHERE AJ_CODE='"+docMap.get("AJ_CODE")+"' AND JNXX_NO="+jnxxno))) 
			{
				System.out.println("为空=======");
				if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxx, docMap)))
				{
					flag = true;
				}
				else 
				{
					System.out.println("目录插入失败！"+BasicParamString.getParseString(insertJnxx, docMap));
					flag = false;
					break;
				}
			}
			
		}
		return flag;
	}

	private static boolean doJnxxList(Object flzl, String jnxxTitle, String jnxxno, String itemOrder, Map docMap,
			boolean bRet, DBExecuteTranMgr dbTran, String insertJnxx) {
		boolean flag = false;
		List flzlList = (List)flzl;
		for (int i = 0; i < flzlList.size(); i++)
		{
			jnxxTitle = (String) ((Map) flzlList.get(i)).get("jnxxname");
			jnxxno=(String) ((Map) flzlList.get(i)).get("jnxxnum");
			if (BasicStringUtil.isNullString(itemOrder))
			{
				itemOrder = "1";
			}

			docMap.put("ITEM_ORDER", itemOrder);
			docMap.put("JNXX_NO", jnxxno);
			docMap.put("JNXX_TITLE", jnxxTitle);
			if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxx, docMap)))
			{
				System.out.println("目录插入成功！"+BasicParamString.getParseString(insertJnxx, docMap));
				flag = true;
			}
			else 
			{
				System.out.println("目录插入失败！"+BasicParamString.getParseString(insertJnxx, docMap));
				flag = false;
				break;
			}

		}
		return flag;
	}

	private static boolean createAjxx(DBExecuteTranMgr dbTran, Map xmlMap, Map docMap) {
		boolean bRet = false;

		System.out.println("docMap====>>>>"+docMap);
		String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always",
				BasicDateUtil.getCurrentYearString() + "-" + docMap.get("AJ_TYPE") + "-"
						+ docMap.get("field03"));
		ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");

		
		docMap.put("FIELD01", (((Map) xmlMap.get("flzlGD")).get("field01")));
		docMap.put("FIELD02", (((Map) xmlMap.get("flzlGD")).get("field02")));
		docMap.put("FIELD03", (docMap.get("BUSINESS_CODE")));
		docMap.put("FIELD04", (((Map) xmlMap.get("flzlGD")).get("field04")));
		docMap.put("FIELD05", (((Map) xmlMap.get("flzlGD")).get("field05")));
		docMap.put("FIELD06", (((Map) xmlMap.get("flzlGD")).get("field06")));
		docMap.put("FIELD07", (((Map) xmlMap.get("flzlGD")).get("field07")));
		docMap.put("FIELD08", (((Map) xmlMap.get("flzlGD")).get("field08")));
		docMap.put("AJ_SCANMAN", "libo");
		docMap.put("user", "libo");
		docMap.put("MODE", "scan");
		docMap.put("AJ_BRANCH", "999");
		docMap.put("AJ_SCANBRANCH", "999");
		docMap.put("FLOW_CODE", "0");
		docMap.put("AJ_NAME", (((Map) xmlMap.get("flzlGD")).get("field03")));
		docMap.put("AJ_DATE", (((Map) xmlMap.get("flzlGD")).get("field02")));
		docMap.put("AJ_YEAR", ((String)(((Map) xmlMap.get("flzlGD")).get("field02"))).substring(0, 4));
		docMap.put("AJ_NO", ajNo);
		String newAjCode = BasicDateUtil.getCurrentYearString() + docMap.get("AJ_BRANCH")
				+ docMap.get("AJ_TYPE")+ajNo;
		docMap.put("AJ_CODE", newAjCode);

		String insertSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_SCANMAN,AJ_TYPE,AJ_NO,AJ_DATE,AJ_YEAR,AJ_NAME,AJ_BRANCH,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08) VALUES('{:AJ_CODE}','{:AJ_SCANMAN}','{:AJ_TYPE}','{:AJ_NO}','{:AJ_DATE}','{:AJ_YEAR}','{:AJ_NAME}','{:AJ_BRANCH}','{:AJ_SCANBRANCH}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}')";
		if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, docMap))) 
		{
			bRet = true;
		}
		return bRet;
	}

	private static Map getDataFromXml(String readFileString, Map resultMap) {
		Map xmlMap = new HashMap();

		System.out.println("读取xml....");
		try
		{
			Document document = DocumentHelper.parseText(readFileString);
			Element root = document.getRootElement();
			return elementToMap(xmlMap,root);
		}
		catch (DocumentException e)
		{
			resultMap.put("code", "0");
			resultMap.put("message", "XML格式不正确！请检查原因！");
			return null;
		}

	}

	private static Map elementToMap(Map xmlMap, Element root) {
		List eles = root.elements();
		if(eles.size()>0)
		{
			Map childMap = new HashMap();
			for(int i=0;i<eles.size();i++)
			{
				Element childEle = (Element)eles.get(i);
				String eleName = childEle.getName();
				Object obj = childMap.get(eleName);
				if(obj==null)
				{
					elementToMap(childMap,childEle);
				}
				else
				{
					if(obj instanceof Map)
					{
						List eleList = new ArrayList();
						eleList.add(childMap.remove(eleName));
						elementToMap(childMap,childEle);
						eleList.add(childMap.remove(eleName));
						childMap.put(eleName, eleList);
					}
					else
					{
						elementToMap(childMap,childEle);
						((List)obj).add(childMap.remove(eleName));
						childMap.put(eleName, obj);
					}
				}
			}
			xmlMap.put(root.getName(), childMap);
		}
		else
		{
			xmlMap.put(root.getName(), root.getTextTrim());
		}
		return xmlMap;
	}

}
