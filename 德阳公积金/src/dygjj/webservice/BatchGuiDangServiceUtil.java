package dygjj.webservice;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import dygjj.webservice.util.WebserviceUtil;
import org.apache.log4j.Logger;

import javax.activation.DataHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class BatchGuiDangServiceUtil
{
	Logger logger = Logger.getLogger(BatchGuiDangServiceUtil.class.getName());
	String message = "";
	Map<String, Object> resultMap = new TreeMap<String, Object>();

	public String guiDangBatchFile(DataHandler gdwjb)
	{
		Map<String, Object> returnMap = new TreeMap<String, Object>();
		List<Map> qdList = new ArrayList<Map>();

		boolean flag = false;

		if (gdwjb != null)
		{
			DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(BatchGuiDangServiceUtil.class.getName());

			dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE BASIC_BATCH_GUIDANGMARK_INFO SET MARK_FLAG='1'");

			WebserviceUtil util = new WebserviceUtil();

			String zipFilePath = util.getZipFile(gdwjb);
			if (BasicStringUtil.isNotNullString(zipFilePath) && BasicFileUtil.isExistFile(zipFilePath) && BasicFileUtil.getFileSize(zipFilePath) > 0)
			{
				String destDir = BasicStringUtil.cutRightString(zipFilePath, ".zip".length());
				BasicFileUtil.makeDirectory(destDir);

				logger.info("zipFilePath:" + zipFilePath + "    destDir:" + destDir);

				if (util.unZip(zipFilePath, destDir, "utf-8"))
				{
					List<String> list = util.getListFromXml(BasicFileUtil.getMakeStandardFilePath(destDir, "FLZLGD.xml"));
					logger.info(list);

					for (int i = 0; i < list.size(); i++)
					{
						if (uploadFile(dbTranMgr, util, destDir, list.get(i)))
						{
							flag = true;
						}

						qdList.add(resultMap);
					}
				}
			}

			dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE BASIC_BATCH_GUIDANGMARK_INFO SET MARK_FLAG='0'");
		}
		else
		{
			message = "接收参数存在空值！";
		}

		returnMap.put("code", "0");

		if (flag)
		{
			returnMap.put("code", "1");
		}

		returnMap.put("message", message);
		returnMap.put("fhqd", qdList);


		return BasicJsonUtil.getJsonFromMap(returnMap);
	}

	public boolean uploadFile(DBExecuteTranMgr dbTranMgr, WebserviceUtil util, String folderPath, String fileName)
	{
		resultMap = new TreeMap<String, Object>();

		String zipFilePath = BasicFileUtil.getMakeStandardFilePath(folderPath, fileName);

		String destDir = BasicStringUtil.cutRightString(zipFilePath, ".zip".length());
		BasicFileUtil.makeDirectory(destDir);

		logger.info("zipFilePath:" + zipFilePath + "    destDir:" + destDir);
		boolean flag = false;

		if (util.unZip(zipFilePath, destDir, "utf-8"))
		{
			Map<String, Object> xmlMap = util.getAjxxMapFromXml(BasicFileUtil.getMakeStandardFilePath(destDir, "FLZLGD.xml"));
			logger.info(xmlMap);

			String ajType = util.getAjTypeFromBusiness(dbTranMgr, (String) xmlMap.get("AJTYPE"));
			logger.info("ajType:" + ajType);
			if (BasicStringUtil.isNotNullString(ajType))
			{
				xmlMap.put("AJ_TYPE", ajType);

				String ajDate = (String) xmlMap.get("YWRQ");
				String ajYear = ajDate.substring(0, 4);

				String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
				ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");

				xmlMap.put("AJ_NO", ajNo);

				if (dbTranMgr.beginTran(docAjxxJnxxUploadServiceUtil.class.getName()))
				{
					if (util.addAjxx(dbTranMgr, xmlMap))
					{
						flag = true;
					}
					else
					{
						flag = false;
						message = "归档案卷添加失败！";
					}
				}

				if (flag)
				{
					dbTranMgr.commitTran();

					if (util.appendFile(dbTranMgr, xmlMap, destDir))
					{
						flag = true;
						message = "文件归档成功！";
						resultMap.put("code", "1");
					}
					else
					{
						message = "文件上传失败！";
						flag = false;
						resultMap.put("code", "0");
					}

					resultMap.put("datm", xmlMap.get("DATM"));

					BasicFileUtil.deleteFolder(destDir);
					BasicFileUtil.deleteFile(zipFilePath);
				}
				else
				{
					dbTranMgr.rollbackTran();
				}
			}
			else
			{
				message = "业务代码未配置！";
				logger.info("业务代码未配置！");
			}
		}
		else
		{
			message = "归档文件压缩包解压失败！";
		}

		resultMap.put("message", message);

		return flag;
	}
}