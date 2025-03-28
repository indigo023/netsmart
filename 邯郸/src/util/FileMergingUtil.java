package util;

import basic.*;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.pdf.pdfoperator.ImageToPdf;
import rsmemory.pdf.pdfoperator.MergeToPdf;
import systemconfig.systemConfigMgr;

import javax.activation.DataHandler;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class FileMergingUtil
{
	public static final String firstJnxxNo = "150000";
	public static final String imageJnxxNo = "150001";
	public static final String pdfJnxxNo = "150002";
	public static final int singleFileSize = 1048576;
	public static final double compressFloat = 0.8D;
	public static final String[] noContainArray = { "3544", "3551", "3552", "3569", "3576", "3577", "3608", "3616", "3617", "3645", "3652", "3653", "3684", "3691", "3692" };
	static final String preAllPdfName = "all-";
	static final String newAllPdfName = "new-";

	public static boolean insertFile(DBExecuteTranInterface dbTran, String destZipPath, Map flzlGdMap)
	{
		boolean bRet = false;

		docClient client = BusinessUtil.getDocClient();

		if (client == null)
		{
			System.out.println("文档服务器连接失败");
			return false;
		}

		String ajCode = (String)flzlGdMap.get("ajcode");
		String field01 = (String)flzlGdMap.get("field01");
		String jnxxNum = "";
		String fileMc = "";

		String jnxxNoSize = (String)flzlGdMap.get("jnxxnoSize");
		String jnxxNumFileSize = "";

		for (int i = 0; i < BasicNumberUtil.getNumber(jnxxNoSize); i++)
		{
			jnxxNum = (String)flzlGdMap.get("jnxxnum-" + i);
			client.setLocalDirectory(BasicFileUtil.getMakeFilePath(destZipPath, field01, jnxxNum));

			if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0"))
			{
				if (client.cleanDocument(ajCode, jnxxNum))
				{
					System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  成功！");
					bRet = true;
				}
				else
				{
					System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  失败！" + client.getMessage());
					bRet = false;
					break;
				}
			}
			else
			{
				bRet = true;
			}

			if ((bRet) && (client.openDocument(ajCode, jnxxNum, 1)))
			{
				jnxxNumFileSize = (String)flzlGdMap.get(jnxxNum + ".fileSize");

				for (int j = 0; j < BasicNumberUtil.getNumber(jnxxNumFileSize); j++)
				{
					fileMc = (String)flzlGdMap.get(jnxxNum + ".filemc-" + j);

					if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_DESC='" + fileMc + "'"))
					{
						bRet = true;
					}
					else if (BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(destZipPath, field01, jnxxNum, fileMc)))
					{
						client.setFileDesc(fileMc);
						if (client.appendFile(fileMc))
						{
							bRet = true;
							System.out.println("文件上传成功！");
						}
						else
						{
							System.out.println("文件上传失败！" + client.getMessage());
							bRet = false;
							break;
						}
					}
					else
					{
						bRet = false;
						System.out.println("文件不存在！" + BasicFileUtil.getMakeFilePath(destZipPath, field01, fileMc));
						break;
					}
				}

				if (!bRet)
				{
					bRet = false;
					break;
				}
			}
			else
			{
				System.out.println("打开文档失败！" + client.getMessage());
				bRet = false;
				break;
			}

			client.closeDocument();
		}

		client.disConnectServer();

		return bRet;
	}

	public static boolean downloadFile(DBExecuteTranInterface dbTran, String ajCode, String newAjCode, String imageJnxxNo, String pdfJnxxNo)
	{
		boolean bRet = false;

		docClient clientUtil = BusinessUtil.getDocClient();

		if (clientUtil == null)
		{
			System.out.println("文档服务器连接失败！");
			return false;
		}

		String srcFolder = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp", ajCode);
		System.out.println("临时存放文件夹:" + srcFolder);
		clientUtil.setLocalDirectory(srcFolder);

		ImageToPdf imageUtil = new ImageToPdf();
		imageUtil.clearImagePath();

		MergeToPdf pdfUtil = new MergeToPdf();
		pdfUtil.clearPdfPath();

		String jnxxSql = "SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND FILE_NUM > 0 AND JNXX_NO<=150000 ORDER BY JNXX_NO";
		Map jnxxMap = dbTran.ExecuteSelectAllSQL(jnxxSql);
		Map jnxxTmpMap = null;
		String jnxxNo = "";

		jnxxTmpMap = (Map)jnxxMap.get(String.valueOf(jnxxMap.size() - 1));
		jnxxNo = (String)jnxxTmpMap.get("JNXX_NO");

		if (clientUtil.openDocument(ajCode, jnxxNo, 1))
		{
			String selectFile = "SELECT FILE_NAME,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " ORDER BY PAGE_NO";
			Map fileMap = dbTran.ExecuteSelectAllSQL(selectFile);

			if (mergeFile(clientUtil, fileMap, srcFolder, imageUtil, pdfUtil, jnxxNo))
			{
				bRet = true;
			}
			else
			{
				bRet = false;
			}
		}
		else
		{
			bRet = false;
			System.out.println("打开案卷失败！" + clientUtil.getMessage());
		}

		clientUtil.closeDocument();

		if (bRet)
		{
			bRet = false;

			for (int i = 1; i < jnxxMap.size() - 1; i++)
			{
				jnxxTmpMap = (Map)jnxxMap.get(String.valueOf(i));
				jnxxNo = (String)jnxxTmpMap.get("JNXX_NO");

				if (dbTran.isExistsData("SELECT JNXX_NO FROM DK_NOTCOMBINE_JNXX WHERE JNXX_NO=" + jnxxNo + "  AND COMBINE_FLAG=0 "))
				{
					bRet = true;
				}
				else
				{
					if (clientUtil.openDocument(ajCode, jnxxNo, 1))
					{
						String selectFile = "SELECT FILE_NAME,FILE_SIZE,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " ORDER BY PAGE_NO";
						Map fileMap = dbTran.ExecuteSelectAllSQL(selectFile);

						if (mergeFile(clientUtil, fileMap, srcFolder, imageUtil, pdfUtil, jnxxNo))
						{
							bRet = true;
						}
						else
						{
							bRet = false;
							break;
						}
					}
					else
					{
						bRet = false;
						System.out.println("打开案卷失败!" + clientUtil.getMessage());
						break;
					}

					clientUtil.closeDocument();
				}
			}
		}
		clientUtil.disConnectServer();

		if (bRet)
		{
			bRet = false;

			String pdfName1 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "1.pdf";
			String pdfName2 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "2.pdf";
			String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

			String newPdfName2 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "2.pdf";
			String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

			String pdfAbsolutePath1 = BasicFileUtil.getMakeFilePath(srcFolder, pdfName1);
			String pdfAbsolutePath2 = BasicFileUtil.getMakeFilePath(srcFolder, pdfName2);
			String pdfAbsolutePath3 = BasicFileUtil.getMakeFilePath(srcFolder, pdfName3);

			Map paraMap = new HashMap();

			if ((imageUtil.ImageToPdf(pdfAbsolutePath1)) && (addTransferImage(dbTran, srcFolder, pdfAbsolutePath1, pdfAbsolutePath3, pdfName3, ajCode)))
			{
				System.out.println("IMAGES产生PDF");

				paraMap.put("AJ_CODE", ajCode);
				paraMap.put("JNXX_NO", imageJnxxNo);
				paraMap.put("FILE_TYPE", "image");
				paraMap.put("PDF_PATH", srcFolder);
				paraMap.put("PDF_NAME", pdfName3);
				paraMap.put("PDF_NEWNAME", newPdfName3);
				paraMap.put("SIGN_FLAG", "0");

				if (addCombineInfo(dbTran, paraMap))
				{
					if (appendFile(dbTran, ajCode, newAjCode, pdfAbsolutePath3, imageJnxxNo, pdfName3))
					{
						bRet = true;
					}
				}
			}

			if (bRet)
			{
				bRet = false;

				if ((pdfUtil.vcPdfFile.size() > 0) && (pdfUtil.mergePdfFile(pdfAbsolutePath2)))
				{
					paraMap.put("JNXX_NO", pdfJnxxNo);
					paraMap.put("FILE_TYPE", "pdf");
					paraMap.put("PDF_PATH", srcFolder);
					paraMap.put("PDF_NAME", pdfName2);
					paraMap.put("PDF_NEWNAME", newPdfName2);
					paraMap.put("SIGN_FLAG", "1");

					System.out.println("PDFS产生PDF");

					if (addCombineInfo(dbTran, paraMap))
					{
						if (appendFile(dbTran, ajCode, newAjCode, pdfAbsolutePath2, pdfJnxxNo, pdfName2))
						{
							bRet = true;
						}
					}
				}
			}
		}

		return bRet;
	}

	public static boolean addTransferImage(DBExecuteTranInterface dbTran, String srcFolder, String oldFilePath, String newFilePath, String newFileName, String ajCode)
	{
		boolean bRet = false;

		System.out.println("PDF转换成IMAGES");

		MergeToPdf pdfUtil = new MergeToPdf();
		pdfUtil.clearPdfPath();

		pdfUtil.addPdfPath(oldFilePath);

		Map transferMap = dbTran.ExecuteSelectAllSQL("SELECT JNXX_NO FROM DK_NOTCOMBINE_JNXX WHERE COMBINE_FLAG=1 ");
		
		Map tmpMap = null;
		System.out.println("transferMap.size():" + transferMap.size());
		for (int iNum = 1; iNum < transferMap.size(); iNum++)
		{
			tmpMap = (Map)transferMap.get(String.valueOf(iNum));
			System.out.println("tmpMap:" + tmpMap.toString());
			if (addTransferImageToPdf(dbTran, pdfUtil, tmpMap, srcFolder, ajCode))
			{
				bRet = true;
			}
			else
			{
				bRet = false;
				break;
			}
		}
		
		System.out.println("bRet1:" + bRet);
		if (bRet)
		{
			bRet = false;

			System.out.println("pdfUtil.vcPdfFile.size():" + pdfUtil.vcPdfFile.size());
			System.out.println("newFilePath:" + newFilePath);

			if ((pdfUtil.vcPdfFile.size() > 0) && (pdfUtil.mergePdfFile(newFilePath)))
			{
				bRet = true;
			}
			else 
			{
				System.out.println("PDF生成失败！");
			}
		}

		return bRet;
	}

	public static boolean addTransferImageToPdf(DBExecuteTranInterface dbTran, MergeToPdf pdfUtil, Map jnxxMap, String srcFolder, String ajCode)
	{
		boolean bRet = false;

		String selectSql = "SELECT FILE_NAME,PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO={:JNXX_NO} ORDER BY PAGE_NO";

		Map fileMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selectSql, jnxxMap));
		Map fileTmpMap = null;

		String fileName = "";
		System.out.println("fileMap:" + fileMap.toString());
		if (fileMap.size() > 1)
		{
			for (int iNum = 1; iNum < fileMap.size(); iNum++)
			{
				fileTmpMap = (Map)fileMap.get(String.valueOf(iNum));

				fileName = (String)fileTmpMap.get("FILE_NAME");
				System.out.println("fileName:" + fileName);
				System.out.println("srcFolder:" + BasicFileUtil.getMakeFilePath(srcFolder, fileName));
				if ((isPdfFile(fileName)) && (pdfUtil.addPdfPath(BasicFileUtil.getMakeFilePath(srcFolder, fileName))))
				{
					bRet = true;
				}
				else
				{
					bRet = true;
				}

				System.out.println("fileName:" + bRet);
			}
		}
		else
		{
			bRet = true;
		}

		System.out.println("bRet:" + bRet);

		return bRet;
	}

	public static boolean mergeFile(docClient client, Map fileMap, String srcFolder, ImageToPdf imageUtil, MergeToPdf pdfUtil, String jnxxNo)
	{
		boolean bRet = false;

		Map fileTmpMap = null;

		String fileName = "";
		String fileSize = "";

		for (int j = 1; j < fileMap.size(); j++)
		{
			fileTmpMap = (Map)fileMap.get(String.valueOf(j));
			fileName = (String)fileTmpMap.get("FILE_NAME");
			fileSize = (String)fileTmpMap.get("FILE_SIZE");
			
			if (client.loadFile(j, fileName))
			{
				System.out.println("文件下载成功!");
				if (fileMerging(fileSize, fileName, srcFolder, imageUtil, pdfUtil, jnxxNo))
				{
					bRet = true;
					System.out.println("文件合并成功!");
				}
				else
				{
					bRet = false;
					System.out.println("文件合并失败!");
					break;
				}
			}
			else
			{
				bRet = true;
				System.out.println("文件下载失败!" + client.getMessage());
			}

		}

		return bRet;
	}

	public static Map getDataFromXml(DBExecuteTranInterface dbTran, String xmlPath, String ajCode)
	{
		HashMap zipDataMap = new HashMap();
		try
		{
			SAXReader reader = new SAXReader();
			Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(xmlPath, "FLZLGD.xml")));

			if (document != null)
			{
				String sfzh = null;
				String xingming = null;
				String sfbm = "";
				String zjlx = "";
				Element flzlElement = null;
				String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();

				zipDataMap.put("field01", field01);
				zipDataMap.put("ajcode", ajCode);

				List flzlList = document.selectNodes("/flzlGD/person/signperson");
				zipDataMap.put("flzlSize", String.valueOf(flzlList.size()));

				for (int i = 0; i < flzlList.size(); i++)
				{
					flzlElement = (Element)flzlList.get(i);
					sfzh = flzlElement.elementTextTrim("sfzh");
					zipDataMap.put("sfzh-" + i, sfzh);
					xingming = flzlElement.elementTextTrim("xingming");
					zipDataMap.put("xingming-" + i, xingming);
					sfbm = flzlElement.elementTextTrim("sfbm");
					zipDataMap.put("sfbm-" + i, sfbm);
					zjlx = flzlElement.elementTextTrim("zjlx");
					zipDataMap.put("zjlx-" + i, zjlx);
				}

				String jnxxnum = "";
				String filecount = "";
				List flzlList2 = document.selectNodes("/flzlGD/flzl/jnxxno");
				List fileList = null;
				Element fileElement = null;
				zipDataMap.put("jnxxnoSize", String.valueOf(flzlList2.size()));

				for (int i = 0; i < flzlList2.size(); i++)
				{
					flzlElement = (Element)flzlList2.get(i);
					jnxxnum = flzlElement.elementTextTrim("jnxxnum");
					zipDataMap.put("jnxxnum-" + i, jnxxnum);
					filecount = flzlElement.elementTextTrim("filecount");
					zipDataMap.put("filecount-" + i, filecount);

					fileList = flzlElement.selectNodes("file");
					zipDataMap.put(jnxxnum + ".fileSize", String.valueOf(fileList.size()));

					for (int j = 0; j < fileList.size(); j++)
					{
						fileElement = (Element)fileList.get(j);
						zipDataMap.put(jnxxnum + ".fileno-" + j, fileElement.elementTextTrim("fileno"));
						zipDataMap.put(jnxxnum + ".filemc-" + j, fileElement.elementTextTrim("filemc"));
						zipDataMap.put(jnxxnum + ".fileflag-" + j, fileElement.elementTextTrim("fileflag"));
					}
				}

				System.out.println("zipDataMap:" + zipDataMap);
			}
		}
		catch (DocumentException e)
		{
			e.printStackTrace();
			zipDataMap = null;
		}

		return zipDataMap;
	}

	public static boolean isImageFile(String fileStr)
	{
		boolean bRet = false;

		if (BasicStringUtil.isNotNullString(fileStr))
		{
			fileStr = fileStr.toUpperCase();

			if ((fileStr.endsWith(".PNG")) || 
					(fileStr.endsWith(".JPG")) || 
					(fileStr.endsWith(".GIF")) || 
					(fileStr.endsWith(".JPEG")))
			{
				bRet = true;
			}
		}

		return bRet;
	}

	public static boolean isPdfFile(String fileStr)
	{
		boolean bRet = false;

		if (BasicStringUtil.isNotNullString(fileStr))
		{
			fileStr = fileStr.toUpperCase();

			if (fileStr.endsWith(".PDF"))
			{
				bRet = true;
			}
		}

		return bRet;
	}

	private static boolean fileMerging(String fileSize, String fileName, String srcFolder, ImageToPdf imageUtil, MergeToPdf pdfUtil, String jnxxNo)
	{
		boolean bRet = false;

		if (DBExecuteMgr.isExistsData("SELECT JNXX_NO FROM DK_NOTCOMBINE_JNXX WHERE JNXX_NO=" + jnxxNo + "  AND COMBINE_FLAG=1 "))
		{
			bRet = true;
			return bRet;
		}

		int indexInt = fileName.indexOf(".");

		String preFileName = fileName.substring(0, indexInt);
		String aftFileName = fileName.substring(indexInt);

		String compressFileName = preFileName + "-2" + aftFileName;

		if (isImageFile(fileName))
		{
			System.out.println("是image文件，添加image到PDF!");

			if (BasicNumberUtil.getNumber(fileSize) > 1048576)
			{
				System.out.println("文件过大");

				if (BusinessUtil.CompressImage(BasicFileUtil.getMakeFilePath(srcFolder, fileName), BasicFileUtil.getMakeFilePath(srcFolder, compressFileName), 0.8D))
				{
					System.out.println("文件过大,压缩成功!");
					bRet = true;
				}
				else
				{
					System.out.println("文件过大,压缩报错!");
					bRet = false;
				}
			}
			else
			{
				bRet = true;
				compressFileName = fileName;
			}

			if ((bRet) && (imageUtil.addImagePath(BasicFileUtil.getMakeFilePath(srcFolder, compressFileName))))
			{
				bRet = true;
			}
			else
			{
				bRet = false;
			}
		}
		else if (isPdfFile(fileName))
		{
			System.out.println("是pdf文件，添加pdf到PDF!");
			if (pdfUtil.addPdfPath(BasicFileUtil.getMakeFilePath(srcFolder, fileName)))
			{
				bRet = true;
			}
			else
			{
				bRet = false;
			}
		}
		else 
		{
			bRet = true;
		}
		
		return bRet;
	}

	private static boolean addCombineInfo(DBExecuteTranInterface dbTran, Map paraMap)
	{
		boolean bRet = false;

		String existSql = "SELECT AJ_CODE FROM COMBINE_PDF_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
		String updateSql = "UPDATE COMBINE_PDF_INFO SET FILE_TYPE='{:FILE_TYPE}',PDF_NEWNAME='{:PDF_NEWNAME}',PDF_NAME='{:PDF_NAME}',SIGN_FLAG={:SIGN_FLAG} WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
		String addCombineSql = "INSERT INTO COMBINE_PDF_INFO(AJ_CODE,JNXX_NO,FILE_TYPE,PDF_NAME,SIGN_FLAG,PDF_NEWNAME) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:FILE_TYPE}','{:PDF_NAME}',{:SIGN_FLAG},'{:PDF_NEWNAME}')";
		System.out.println(BasicParamString.getParseString(addCombineSql, paraMap));

		if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap)))
		{
			bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, paraMap));
		}
		else
		{
			bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
		}

		return bRet;
	}

	private static boolean appendFile(DBExecuteTranInterface dbTran, String ajCode, String newAjCode, String pdfAbsolutePath, String pdfJnxxNo, String pdfFileName)
	{
		boolean bRet = false;

		docClient client = getDocClient();

		if (client != null)
		{
			System.out.println("文档服务连接成功");

			if (DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + pdfJnxxNo))
			{
				bRet = client.cleanDocument(ajCode, pdfJnxxNo);
				System.out.println("案卷:" + ajCode + "  目录:" + pdfJnxxNo + "清空" + bRet);
			}
			else
			{
				bRet = true;
			}

			if ((bRet) && (client.openDocument(ajCode, pdfJnxxNo, 1)))
			{
				System.out.println("案卷:" + ajCode + "  目录:" + pdfJnxxNo + "清空成功,并打开案卷成功");
				client.setFileDesc(pdfFileName);

				if (client.appendFile(pdfAbsolutePath))
				{
					System.out.println(pdfFileName + "上传成功!");
					bRet = true;
				}
			}
			else
			{
				bRet = false;
				System.out.println("打开案卷失败!" + client.getMessage());
			}

			client.closeDocument();

			System.out.println("备份文件");

			if (!DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + newAjCode + "' AND JNXX_NO=" + pdfJnxxNo))
			{
				System.out.println("目录不存在！");
				String fieldValue = DBExecuteMgr.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + pdfJnxxNo);
				addJnxxRecord(dbTran, newAjCode, pdfJnxxNo, fieldValue);
			}

			if (DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + newAjCode + "' AND JNXX_NO=" + pdfJnxxNo))
			{
				bRet = client.cleanDocument(newAjCode, pdfJnxxNo);
				System.out.println("备份案卷:" + newAjCode + "  目录:" + pdfJnxxNo + "清空" + bRet);
			}
			else
			{
				bRet = true;
			}

			if ((bRet) && (client.openDocument(newAjCode, pdfJnxxNo, 1)))
			{
				System.out.println("备份案卷:" + newAjCode + "  目录:" + pdfJnxxNo + "清空成功,并打开备份案卷成功");
				client.setFileDesc(pdfFileName);

				if (client.appendFile(pdfAbsolutePath))
				{
					System.out.println(pdfFileName + "备份成功!");
					bRet = true;
				}
			}
			else
			{
				bRet = false;
				System.out.println("打开备份案卷失败!" + client.getMessage());
			}

			client.closeDocument();
		}
		else
		{
			System.out.println("文档服务连接失败!");
		}

		client.disConnectServer();

		return bRet;
	}

	private static docClient getDocClient()
	{
		docClient client = new docClient();
		String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}

	public static String setReturnJson(Map datamap)
	{
		JSONObject jObject = new JSONObject();
		jObject.putAll(datamap);

		return jObject.toString();
	}

	public static String uploadFile(DataHandler dataHandler)
	{
		OutputStream out = null;
		InputStream in = null;
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String timeStamp = sdf.format(new Date()).trim();

		timeStamp = timeStamp + BasicStringUtil.getRandomString(4);

		String srcFolder = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp");
		System.out.println("系统配置的路径:" + srcFolder);

		String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), timeStamp + ".zip");
		System.out.println("压缩文件临时路径:" + destZipFilePath);
		try
		{
			File fileSave = new File(destZipFilePath);
			in = dataHandler.getInputStream();
			out = new FileOutputStream(fileSave);

			byte[] buf = new byte[1024];
			int len;
			while ((len = in.read(buf)) != -1)
			{
				out.write(buf, 0, len);
				out.flush();
			}
		}
		catch (IOException e)
		{
			e.printStackTrace();
			System.out.println("dataHandler 路径错误!!");
			return null;
		}
		finally
		{
			try
			{
				if (in != null)
				{
					in.close();
					in = null;
				}
				if (out != null)
				{
					out.close();
					out = null;
				}
			}
			catch (IOException e)
			{
				e.printStackTrace();
				System.out.println("文件流关闭异常,上传文件失败!");
				return null;
			}
		}

		return destZipFilePath;
	}

	public static boolean useLoop(String[] arr, String targetValue)
	{
		String[] arrayOfString = arr; int j = arr.length; for (int i = 0; i < j; i++) { String s = arrayOfString[i];

		if (s.equals(targetValue)) {
			return true;
		}
		}
		return false;
	}

	public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajCode, String flzlNo, String flzlMc)
	{
		boolean bRet = false;

		String selSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;

		if (dbTran.isExistsData(selSql))
		{
			System.out.println("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
			bRet = true;
		}
		else
		{
			String itemOrder = dbTran.getFirstSQLFieldValue("SELECT NVL(MAX(ITEM_ORDER),0)+1 FROM  WHERE AJ_CODE='" + ajCode + "'");

			if (BasicStringUtil.isNullString(itemOrder))
			{
				itemOrder = "1";
			}

			Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

			System.out.println("-----------------------------------fieldMap:" + fieldMap);
			DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
			dbField.addInsertField(new DbField("AJ_CODE", (String)fieldMap.get("AJ_CODE")));
			dbField.addInsertField(new DbField("AJ_YEAR", (String)fieldMap.get("AJ_YEAR")));
			dbField.addInsertField(new DbField("AJ_TYPE", (String)fieldMap.get("AJ_TYPE")));
			dbField.addInsertField(new DbField("AJ_BRANCH", (String)fieldMap.get("AJ_BRANCH")));
			dbField.addInsertField(new DbField("AJ_ONEEVENT", (String)fieldMap.get("AJ_ONEEVENT")));
			dbField.addInsertField(new DbField("JNXX_DATE", (String)fieldMap.get("JNXX_DATE")));
			dbField.addInsertField(new DbField("JNXX_NO", flzlNo));
			dbField.addInsertField(new DbField("JNXX_TITLE", flzlMc));
			dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder));

			bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
		}

		return bRet;
	}
}