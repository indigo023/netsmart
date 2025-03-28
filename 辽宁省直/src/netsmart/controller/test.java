package netsmart.controller;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FilenameUtils;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;

public class test
{
	public static Map handleFlzlXMLMap(String xmlPath, HashMap ajxxDataMap)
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

				String busiflowno = document.selectSingleNode("/root/busiflowno").getText().trim();

				String paperid = null;
				String corpid = null;
				String corpname = null;
				String corpacctno = null;
				String custname = null;
				String custid = null;
				String persgjno = null;
				if (document.selectSingleNode("/root/corpid") != null)
				{
					corpid = document.selectSingleNode("/root/corpid").getText().trim();
				}
				if (document.selectSingleNode("/root/corpname") != null)
				{
					corpname = document.selectSingleNode("/root/corpname").getText().trim();
				}
				if (document.selectSingleNode("/root/paperid") != null)
				{
					paperid = document.selectSingleNode("/root/paperid").getText().trim();
				}
				if (document.selectSingleNode("/root/corpacctno") != null)
				{
					corpacctno = document.selectSingleNode("/root/corpacctno").getText().trim();
				}
				if (document.selectSingleNode("/root/custname") != null)
				{
					custname = document.selectSingleNode("/root/custname").getText().trim();
				}
				if (document.selectSingleNode("/root/custid") != null)
				{
					custid = document.selectSingleNode("/root/custid").getText().trim();
				}
				if (document.selectSingleNode("/root/persgjno") != null)
				{
					persgjno = document.selectSingleNode("/root/persgjno").getText().trim();
				}

				String contractno = null;
				String projname = null;
				if (document.selectSingleNode("/root/contractno") != null)
				{
					contractno = document.selectSingleNode("/root/contractno").getText().trim();
				}

				if (document.selectSingleNode("/root/projname") != null)
				{
					projname = document.selectSingleNode("/root/projname").getText().trim();
				}

				if (document.selectSingleNode("/root/khmc") != null)
				{
					String khmc = document.selectSingleNode("/root/khmc").getText().trim();
					xmlDataMap.put("khmc", khmc);
				}
				else
				{
					//logger.error("/root/khmc 为空");
					System.out.println("/root/khmc 为空");
					if (BasicStringUtil.isNotNullString(custname))
					{
						xmlDataMap.put("khmc", custname);
						System.out.println("khmc设置为  " + custname);
					}
					else if (BasicStringUtil.isNotNullString(corpname))
					{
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
				xmlDataMap.put("busiflowno", busiflowno);
				ajxxDataMap.put("mode", "scan");

				System.out.println("xmlDataMap======= \n" + xmlDataMap);
				String businessCode = busino + busifuncno;
				System.out.println("businessCode  " + businessCode);

				Iterator iterator = xmlDataMap.keySet().iterator();
				while (iterator.hasNext())
				{
					String s = String.valueOf(iterator.next()).toUpperCase();
					String ajxxField = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + s + "'");
					System.out.println("ajxxField sql ===  " + ajxxField);
					if ((ajxxField != null) && (BasicStringUtil.isNotNullString(ajxxField)))
					{
						ajxxDataMap.put(ajxxField, xmlDataMap.get(s));
					}
					else
					{
						// logger.error(s + " 在BASIC_FIELD_INFO表并未配置！");
					}
				}
				String outputDate = busidate.replaceAll("-", "");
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
		catch (DocumentException e)
		{
			e.printStackTrace();
			return null;
		}
		return xmlDataMap;
	}

	public static void main(String[] args)
	{
		String zipFilename = "D:\\test\\ln\\000dd6ad-4760-446c-a6c2-cbc7ffe1846dimageinf_3401000000_340100010023102551691855.zip";
		String destFolder = "D:\\test\\ln";
		String uniCode = "UTF-8";

		unZip(zipFilename, destFolder, uniCode);

		System.out.println(BasicFileUtil.getFileNameNotType(zipFilename));

		String xmlPath = BasicFileUtil.getMakeStandardFilePath(destFolder, BasicFileUtil.getFileNameNotType(zipFilename), "imageinf.xml");
		HashMap ajxxDataMap = new HashMap();
		Map xmlDataMap = handleFlzlXMLMap(xmlPath, ajxxDataMap);
		System.out.println(xmlDataMap);
	}

	public static boolean unZip(String zipFilename, String destFolder, String uniCode)
	{
		System.out.println("开始解压文件");

		BufferedInputStream bis = null;
		BufferedOutputStream bos = null;
		ZipFile zipFile = null;
		try
		{
			zipFile = new ZipFile(zipFilename, uniCode);

			Enumeration e = zipFile.getEntries();
			while (e.hasMoreElements())
			{
				ZipEntry zipEntry = (ZipEntry) e.nextElement();
				String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());
				if (zipEntry.isDirectory())
				{
					File file = new File(outPutPath);
					if (!file.exists())
					{
						file.mkdirs();
					}
				}
				else
				{
					String folderPath = FilenameUtils.getFullPath(outPutPath);
					File file = new File(folderPath);
					if (!file.exists())
					{
						file.mkdirs();
					}
					bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
					bos = new BufferedOutputStream(new FileOutputStream(outPutPath), 1024);

					writeToFile(bis, bos, outPutPath);

					bos.flush();
				}
			}
			return true;
		}
		catch (Exception ex)
		{
			ex.printStackTrace();
			return false;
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
				if (zipFile != null)
				{
					ZipFile.closeQuietly(zipFile);
				}
			}
			catch (IOException e)
			{
				e.printStackTrace();
			}
		}
	}

	private static void writeToFile(BufferedInputStream bis, BufferedOutputStream bos, String destFilePath) throws IOException
	{
		int readCount = 0;
		byte[] data = new byte[1024];
		while ((readCount = bis.read(data, 0, 1024)) != -1)
		{
			bos.write(data, 0, readCount);
		}
		bos.flush();
		bos.close();
	}
}