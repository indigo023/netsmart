package netsmart.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.zip.GZIPInputStream;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.tools.tar.TarEntry;
import org.apache.tools.tar.TarInputStream;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import httpvardefine.RequestDefine;
import httpvardefine.UploadFileField;
import net.sf.json.JSONObject;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

@Controller
@CrossOrigin
@RequestMapping({ "/netsmart/controller/ChchFileUploadAction" })
public class ChchFileUploadAction
{
	Logger logger = LogManager.getLogger(ChchFileUploadAction.class);

	private DBExecuteTranMgr dbTran = new DBExecuteTranMgr(ChchFileUploadAction.class.getName());

	String batchPath = docServerConfig.getConfigString("debug.filepath");

	private boolean addJnxxRecord(String ajcode, String jnxxNo, String jnxx_title)
	{
		Map ajMap = this.dbTran.getSelectSQLFieldMap("SELECT AJ_TYPE,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajcode + "'");
		DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE");
		dbField.addInsertField(new DbField("AJ_CODE", ajcode));
		dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));
		dbField.addInsertField(new DbField("AJ_TYPE", (String) ajMap.get("AJ_TYPE")));
		dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajMap.get("AJ_BRANCH")));
		dbField.addInsertField(new DbField("AJ_ONEEVENT", "0"));
		dbField.addInsertField(new DbField("JNXX_DATE", (String) ajMap.get("AJ_DATE")));
		dbField.addInsertField(new DbField("JNXX_NO", jnxxNo));
		dbField.addInsertField(new DbField("JNXX_TITLE", jnxx_title));
		System.out.println("addJnxxRecord===========  " + dbField.getInsertSql());
		return DBExecuteMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
	}

	public boolean appendFile(String ajCode, String dirPath, docClient docClient, Map xmlDataMap)
	{
		boolean bRet = false;
		int flzlSize = ((Integer) xmlDataMap.get("flzlSize")).intValue();
		String flzlNo = "";
		String jnxxNo = null;
		String jnxxName = null;
		String fileName = null;
		for (int i = 0; i < flzlSize; i++)
		{
			flzlNo = (String) xmlDataMap.get("flzl-" + i);
			jnxxName = (String) xmlDataMap.get("flzlName-" + i);
			docClient.setLocalDirectory(BasicFileUtil.getMakeFilePath(dirPath, flzlNo));

			if (BasicStringUtil.isNotNullString(flzlNo))
			{
				int fileSize = ((Integer) xmlDataMap.get(flzlNo + ".fileSize")).intValue();
				if (fileSize > 0)
				{
					jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE=(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "') AND FILE_CODE='" + flzlNo + "'");

					if (!this.dbTran.isExistsData("SELECT * FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo))
					{
						if (!addJnxxRecord(ajCode, jnxxNo, jnxxName))
						{
							bRet = false;
							logger.info("创建目录失败jnxxNo：" + jnxxNo);
							logger.info(docClient.getMessage());
							return bRet;
						}
					}

					if (docClient.openDocument(ajCode, jnxxNo, 1))
					{
						for (int j = 0; j < fileSize; j++)
						{
							fileName = (String) xmlDataMap.get(flzlNo + ".fileName" + j);
							docClient.setFileDesc(fileName);
							if (docClient.appendFile(fileName))
							{
								bRet = true;
							}
							else
							{
								bRet = false;
								logger.info("append文件失败");
								logger.info(docClient.getMessage());
								return bRet;
							}
						}

						docClient.closeDocument();
					}
					else
					{
						bRet = false;
						logger.info("打开目录失败。" + docClient.getMessage());
						return bRet;
					}
				}
				else
				{
					bRet = true;
					logger.info("无文件");
				}
			}
			else
			{
				bRet = false;
				logger.info("目录编号为空【doctypeno】");
				return bRet;
			}
		}
		return bRet;
	}

	public String convertDateFormat(String inputDate)
	{
		SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat outputFormat = new SimpleDateFormat("yyyyMMdd");

		try
		{
			Date date = inputFormat.parse(inputDate);
			return outputFormat.format(date);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return "";
	}

	public void createDirectory(String outputDir, String subDir)
	{
		File file = new File(outputDir);
		if ((subDir != null) && (!subDir.trim().equals("")))
		{
			file = new File(outputDir + "/" + subDir);
		}
		if (!file.exists())
		{
			if (!file.getParentFile().exists())
			{
				file.getParentFile().mkdirs();
			}
			file.mkdirs();
		}
	}

	@RequestMapping(value = { "/qudaoGuidang" }, method = { org.springframework.web.bind.annotation.RequestMethod.POST }, produces = { "text/json;charset=UTF-8" })
	@ResponseBody
	public String FileUpload(@RequestParam("fileupload") MultipartFile zipfile) throws IOException
	{
		logger.info("欢迎进入网智接口---影像文件上传服务");

		System.out.println("Received file: " + zipfile.getOriginalFilename());
		if (BasicStringUtil.isNullString(this.batchPath))
		{
			logger.error("请配置docmgr-config.xml的debug标签下filepath标签");
		}
		String formattedDate = BasicDateUtil.getCurrentDateString();
		String tempPath = this.batchPath + File.separator + formattedDate;
		if (!BasicFileUtil.isExistFolder(tempPath))
		{
			logger.info("不存在路径 " + tempPath + " ,创建目录");
			if (!BasicFileUtil.makeDirectory(tempPath))
			{
				logger.error("目录创建失败！");
			}
		}
		logger.info("暂存路径  " + tempPath);
		String savePath = String.valueOf(new StringBuilder(tempPath).append(File.separator + zipfile.getOriginalFilename()));
		logger.info("暂存文件路径 " + savePath);
		zipfile.transferTo(new File(savePath));

		Map resultMap = new HashMap();
		try
		{
			String filePath = savePath;
			if (BasicStringUtil.isNotNullString(filePath))
			{
				File file = new File(filePath);
				String fileName = file.getName();
				logger.info("-------文件名称-------：" + fileName);

				String unGzDir = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(filePath), fileName.substring(0, fileName.indexOf(".")));
				boolean bRet = false;
				try
				{
					logger.info("new File(filePath)---new File(\"" + filePath + "\")         unGzDir---" + unGzDir);
					boolean b = unTarGz(new File(filePath), unGzDir);
					if (!b)
					{
						logger.error("unTarGz fail !!!");
					}
					else
					{
						logger.info("unTarGz suc !!!");
						bRet = true;
					}
				}
				catch (IOException e)
				{
					resultMap.put("code", "1007");
					resultMap.put("msg", "压缩包格式错误，解压文件失败");
					e.printStackTrace();
				}
				if (bRet)
				{
					System.out.println("unGzDir------ " + unGzDir);
					Map filePathMap = getDirAndXmlPath(unGzDir);
					if (filePathMap != null)
					{
						String dirPath = (String) filePathMap.get("dirPath");
						String xmlPath = (String) filePathMap.get("xmlPath");
						logger.info("dirPath " + dirPath + ",   xmlPath " + xmlPath);
						HashMap ajxxDataMap = new HashMap();
						Map xmlDataMap = handleFlzlXMLMap(xmlPath, ajxxDataMap);
						if (xmlDataMap != null)
						{
							String field01 = (String) xmlDataMap.get("imageid");
							String businessCode = (String) xmlDataMap.get("busino") + (String) xmlDataMap.get("busifuncno");

							if ("GJ02060".equalsIgnoreCase(businessCode) || "GJ02080".equalsIgnoreCase(businessCode) || "GJ01011".equalsIgnoreCase(businessCode) || "GJ02033".equalsIgnoreCase(businessCode))
							{
								String tqyyfwbm = dbTran.getFirstSQLFieldValue("SELECT TQYYFWBM FROM TQYW_FC WHERE YWLSH='" + field01 + "' AND YWLXDM='" + xmlDataMap.get("busino") + "' AND YWHJBH='" + xmlDataMap.get("busifuncno") + "'");
								if (BasicStringUtil.isNotNullString(tqyyfwbm))
								{
									businessCode = businessCode + tqyyfwbm;
								}
							}

							logger.info("businessCode(busino+busifuncno+tqyyfwbm)--- " + businessCode + "  , field01--- " + field01);
							String ajCode = getAjCode(businessCode, field01);
							logger.info("ajCode是否已经存在--- " + ajCode);
							if (BasicStringUtil.isNullString(ajCode))
							{
								docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);

								System.out.println("final ajxxDataMap   " + ajxxDataMap);
								boolean document = ajxxJnxx.createDocument(businessCode, ajxxDataMap, null);

								if (document)
								{
									ajCode = ajxxJnxx.getAjCode();
									logger.info("Aj_Code:" + ajCode);
									logger.info("getAjName:" + ajxxJnxx.getAjName());
								}
								else
								{
									logger.info("ajxxJnxx.getMessage()--- " + ajxxJnxx.getMessage());
									resultMap.put("code", "3000");
									resultMap.put("msg", "创建案卷失败");
									logger.info("******resultMap******" + resultMap);
									return JSONObject.fromObject(resultMap).toString();
								}
							}
							docClient docClient = getDocClient();
							if (docClient != null)
							{
								if (appendFile(ajCode, dirPath, docClient, xmlDataMap))
								{
									resultMap.put("code", "1000");
									resultMap.put("msg", "成功");

									BasicFileUtil.deleteFile(filePath);
									BasicFileUtil.deleteFolder(dirPath);
								}
								else
								{
									resultMap.put("code", "3000");
									resultMap.put("msg", "文件append失败");
								}
								docClient.disConnectServer();
							}
							else
							{
								resultMap.put("code", "3000");
								resultMap.put("msg", "连接文档服务失败");
							}
						}
						else
						{
							resultMap.put("code", "1005");
							resultMap.put("msg", "xml文件格式错误");
						}
					}
					else
					{
						resultMap.put("code", "1007");
						resultMap.put("msg", "压缩文件目录结构错误");
					}
				}

			}
			else
			{
				resultMap.put("code", "1008");
				resultMap.put("msg", "文件不存在");
			}
		}
		catch (Exception e)
		{
			resultMap.put("code", "3000");
			resultMap.put("msg", "程序未知异常");
			e.printStackTrace();
		}
		logger.info("******resultMap******" + resultMap);
		return JSONObject.fromObject(resultMap).toString();
	}

	@RequestMapping(value = { "/FileUploadTest" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String FileUploadTest(@RequestParam("file") MultipartFile file) throws IOException
	{
		logger.info("欢迎进入网智接口---影像文件上传服务");
		System.out.println("Received file: " + file.getOriginalFilename());
		if (BasicStringUtil.isNullString(this.batchPath))
		{
			logger.error("请配置docmgr-config.xml的debug标签下filepath标签");
		}
		String formattedDate = BasicDateUtil.getCurrentDateString();
		String tempPath = this.batchPath + File.separator + formattedDate;
		if (!BasicFileUtil.isExistFolder(tempPath))
		{
			logger.info("不存在路径 " + tempPath + " ,创建目录");
			if (!BasicFileUtil.makeDirectory(tempPath))
			{
				logger.error("目录创建失败！");
			}
		}
		logger.info("暂存路径  " + tempPath);
		String savePath = String.valueOf(new StringBuilder(tempPath).append(File.separator + file.getOriginalFilename()));
		logger.info("暂存文件路径 " + savePath);
		file.transferTo(new File(savePath));

		return "File upload success!";
	}

	public String getAjCode(String businessCode, String field01)
	{
		String getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))  ";
		return this.dbTran.getFirstSQLFieldValue(getAjCodesql);
	}

	public Map getDirAndXmlPath(String unGzPath)
	{
		System.out.println("into getDirAndXmlPath Method>>>");
		Map fileMap = new HashMap();
		File gzDir = new File(unGzPath);
		File[] listFiles = gzDir.listFiles();
		System.out.println("listFiles.length ###  " + listFiles.length);
		if (listFiles.length == 2)
		{
			for (int i = 0; i < listFiles.length; i++)
			{
				File file = listFiles[i];
				if (file.isDirectory())
				{
					fileMap.put("dirPath", file.getPath());
					System.out.println("dirPath  === " + file.getPath());
				}
				else if (file.getName().lastIndexOf("xml") != -1)
				{
					fileMap.put("xmlPath", file.getPath());
					System.out.println("xmlPath  === " + file.getPath());
				}
				else
				{
					return null;
				}
			}
		}
		else if (listFiles.length == 1)
		{
			File[] files = listFiles[0].listFiles();
			if (files.length == 2)
			{
				for (int i = 0; i < files.length; i++)
				{
					File file = files[i];
					if (file.isDirectory())
					{
						fileMap.put("dirPath", file.getPath());
						System.out.println("dirPath  === " + file.getPath());
					}
					else if (file.getName().lastIndexOf("xml") != -1)
					{
						fileMap.put("xmlPath", file.getPath());
						System.out.println("xmlPath  === " + file.getPath());
					}
					else
					{
						return null;
					}
				}
			}
			else
			{
				System.out.println("listFiles.length != 2");
				logger.error("压缩包内应该总数2个：包含一个影像文件夹和一个影像目录信息xml配置文件！此时总数不等于2，请业务系统按格式传2个");
			}
		}
		else
		{
			System.out.println("listFiles.length != 2");
			logger.error("压缩包内应该总数2个：包含一个影像文件夹和一个影像目录信息xml配置文件！此时总数不等于2，请业务系统按格式传2个");
		}

		return fileMap;
	}

	public docClient getDocClient()
	{
		docClient client = new docClient();

		String ip = docServerConfig.getConfigString("svrAddr");
		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}

	public String getFilePath(HttpServletRequest request)
	{
		Vector vcFile = RequestDefine.getUploadFile(request);
		if (vcFile.size() > 0)
		{
			UploadFileField field = (UploadFileField)vcFile.get(0);
			return field.getUploadFilePath();
		}
		return null;
	}

	public String getRootPath()
	{
		String classPath = ChchFileUploadAction.class.getClassLoader().getResource("/").getPath();
		return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));
	}

	public Map handleFlzlXMLMap(String xmlPath, HashMap ajxxDataMap)
	{
		HashMap xmlDataMap = new HashMap();
		try
		{
			System.out.println("------handleFlzlXMLMap--------");
			SAXReader reader = new SAXReader();
			Document document = reader.read(new File(xmlPath));
			if (document != null)
			{
				String imageid = document.selectSingleNode("/root/imageid").getText().trim();
				String busino = document.selectSingleNode("/root/busino").getText().trim();
				String busifuncno = document.selectSingleNode("/root/busifuncno").getText().trim();

				String centNo = document.selectSingleNode("/root/centNo").getText().trim();
				String busidate = document.selectSingleNode("/root/busidate").getText().trim();
				String businame = document.selectSingleNode("/root/businame").getText().trim();

				String sysid = document.selectSingleNode("/root/sysid").getText().trim();
				String codedeptid = document.selectSingleNode("/root/codedeptid").getText().trim();
				String operid = document.selectSingleNode("/root/operid").getText().trim();

				document.selectSingleNode("/root/busiflowno").getText().trim();

				String paperid = null;
				String corpid = null;
				String corpname = null;
				String corpacctno = null;
				String custname = null;
				String custid = null;
				String persgjno = null;
				if (document.selectSingleNode("/root/corpid") != null) {
					corpid = document.selectSingleNode("/root/corpid").getText().trim();
				}
				if (document.selectSingleNode("/root/corpname") != null) {
					corpname = document.selectSingleNode("/root/corpname").getText().trim();
				}
				if (document.selectSingleNode("/root/paperid") != null) {
					paperid = document.selectSingleNode("/root/paperid").getText().trim();
				}
				if (document.selectSingleNode("/root/corpacctno") != null) {
					corpacctno = document.selectSingleNode("/root/corpacctno").getText().trim();
				}
				if (document.selectSingleNode("/root/custname") != null) {
					custname = document.selectSingleNode("/root/custname").getText().trim();
				}
				if (document.selectSingleNode("/root/custid") != null) {
					custid = document.selectSingleNode("/root/custid").getText().trim();
				}
				if (document.selectSingleNode("/root/persgjno") != null) {
					persgjno = document.selectSingleNode("/root/persgjno").getText().trim();
				}

				String contractno = null;
				String projname = null;
				if (document.selectSingleNode("/root/contractno") != null) {
					contractno = document.selectSingleNode("/root/contractno").getText().trim();
				}
				if (document.selectSingleNode("/root/projname") != null) {
					projname = document.selectSingleNode("/root/projname").getText().trim();
				}

				if (document.selectSingleNode("/root/khmc") != null) {
					String khmc = document.selectSingleNode("/root/khmc").getText().trim();
					xmlDataMap.put("khmc", khmc);
				} else {
					logger.error("/root/khmc 为空");
					if (BasicStringUtil.isNotNullString(custname)) {
						xmlDataMap.put("khmc", custname);
						System.out.println("khmc设置为  " + custname);
					} else if (BasicStringUtil.isNotNullString(corpname)) {
						xmlDataMap.put("khmc", corpname);
						System.out.println("khmc设置为  " + corpname);
					}
				}

				xmlDataMap.put("sysid", sysid);
				xmlDataMap.put("centno", centNo);
				xmlDataMap.put("imageid", imageid);
				xmlDataMap.put("busino", busino);

				xmlDataMap.put("busifuncno", busifuncno);
				xmlDataMap.put("custname", custname);
				xmlDataMap.put("busidate", busidate);
				xmlDataMap.put("businame", businame);
				xmlDataMap.put("paperid", paperid);
				xmlDataMap.put("corpid", corpid);
				xmlDataMap.put("corpacctno", corpacctno);
				xmlDataMap.put("corpname", corpname);
				xmlDataMap.put("codedeptid", codedeptid);
				xmlDataMap.put("custid", custid);
				xmlDataMap.put("persgjno", persgjno);
				xmlDataMap.put("contractno", contractno);
				xmlDataMap.put("projname", projname);
				ajxxDataMap.put("mode", "scan");

				System.out.println("xmlDataMap======= \n" + xmlDataMap);
				String businessCode = busino + busifuncno;
				System.out.println("businessCode  " + businessCode);

				Iterator iterator = xmlDataMap.keySet().iterator();
				while (iterator.hasNext()) {
					String s = String.valueOf(iterator.next());
					String ajxxField = this.dbTran.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + s + "'");
					System.out.println("ajxxField sql ===  " + ajxxField);
					if ((ajxxField != null) && (BasicStringUtil.isNotNullString(ajxxField)))
					{
						ajxxDataMap.put(ajxxField, xmlDataMap.get(s));
					}
					else {
						logger.error(s + " 在BASIC_FIELD_INFO表并未配置！");
					}
				}
				String outputDate = convertDateFormat(busidate);
				System.out.println("outputDate   " + outputDate);
				ajxxDataMap.put("AJ_DATE", outputDate);
				ajxxDataMap.put("AJ_YEAR", busidate.substring(0, 4));

				ajxxDataMap.put("FIELD01", imageid);
				ajxxDataMap.put("AJ_SCANMAN", operid);
				ajxxDataMap.put("AJ_SCANBRANCH", centNo);
				System.out.println("ajxxDataMap  " + ajxxDataMap);

				List flzlList = document.selectNodes("/root/imagedata/docs/doc");

				List fileList = null;
				Element flzlElement = null;
				Element fileElement = null;
				String flzlNo = null;
				String flzlName = null;
				String fileName = null;
				xmlDataMap.put("flzlSize", Integer.valueOf(flzlList.size()));
				for (int i = 0; i < flzlList.size(); i++)
				{
					flzlElement = (Element)flzlList.get(i);
					flzlNo = flzlElement.elementTextTrim("doctypeno");
					flzlName = flzlElement.elementTextTrim("doctypename");
					xmlDataMap.put("flzl-" + i, flzlNo);
					xmlDataMap.put("flzlName-" + i, flzlName);
					fileList = flzlElement.selectNodes("images/imagename");
					xmlDataMap.put(flzlNo + ".fileSize", Integer.valueOf(fileList.size()));

					for (int j = 0; j < fileList.size(); j++)
					{
						fileElement = (Element)fileList.get(j);
						fileName = fileElement.getTextTrim();
						xmlDataMap.put(flzlNo + ".fileName" + j, fileName);
					}
				}
				System.out.println("xmlDataMap  final>>>\n" + xmlDataMap);
			}
		}
		catch (DocumentException e) {
			e.printStackTrace();
			return null;
		}
		return xmlDataMap;
	}

	public boolean unTarGz(File file, String outputDir) throws IOException
	{
		boolean flag = false;
		System.out.println("unTarGz start now---" + outputDir);
		TarInputStream tarIn = null;
		try
		{
			tarIn = new TarInputStream(new GZIPInputStream(new FileInputStream(file)), 2048);

			createDirectory(outputDir, null);

			TarEntry entry = null;
			while ((entry = tarIn.getNextEntry()) != null)
			{
				if (entry.isDirectory())
				{
					entry.getName();
					createDirectory(outputDir, entry.getName());
				}
				else
				{
					File tmpFile = new File(outputDir + "/" + entry.getName());
					createDirectory(tmpFile.getParent() + "/", null);
					OutputStream out = null;
					try
					{
						out = new FileOutputStream(tmpFile);
						int length = 0;

						byte[] b = new byte[2048];

						while ((length = tarIn.read(b)) != -1)
						{
							out.write(b, 0, length);
						}
					}
					catch (IOException ex)
					{
						throw ex;
					}
					finally
					{
						if (out != null)
						{
							out.close();
						}
					}
				}
			}
			flag = true;
		}
		catch (IOException ex)
		{
			throw new IOException("解压归档文件出现异常", ex);
		}
		finally
		{
			try
			{
				if (tarIn != null)
				{
					tarIn.close();
				}
			}
			catch (IOException ex)
			{
				throw new IOException("关闭tarFile出现异常", ex);
			}
		}
		return flag;
	}
}