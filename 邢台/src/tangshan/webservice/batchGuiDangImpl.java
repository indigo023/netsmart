package tangshan.webservice;

import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;

import javax.activation.DataHandler;
import java.util.HashMap;
import java.util.Map;

public class batchGuiDangImpl implements batchGuiDang
{
	public static final Logger logger = Logger.getLogger(batchGuiDangImpl.class.getName());


	@Override
	public String guiDangRequest(String reqTime, String reqMan)
	{
		logger.info("-------start---------进入档案批量文件归档请问询问接口！");
		batchGuiDangRequestImplUtil signUtil = new batchGuiDangRequestImplUtil();
		String retStr = signUtil.getGuiDangRequestResult(reqTime, reqMan);
		logger.info("-------end---------进入档案批量文件归档请问询问接口结束！");
		return retStr;
	}


	@Override
	public String guiDangBatchFile(String ywdataCount, DataHandler dataHandler)
	{
		logger.info("-------start---------进入档案批量文件归档接口！");
		Map resultMap = new HashMap();
		batchGuiDangZipAppendImplUtil signUtil = new batchGuiDangZipAppendImplUtil();
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		if(signUtil.markStartRequestFlag(dbTran,ywdataCount))
		{

			try
			{
				signUtil.getGuiDangRequestResult(ywdataCount, dataHandler, resultMap, dbTran);
			}
			catch(Exception e)
			{
				logger.error("异常了！！！",e);
			}
			finally
			{
				if(!signUtil.markEndRequestFlag(dbTran))
				{
					logger.error("关停拦截标志失败0001！");
					resultMap.put("code", "0");
					resultMap.put("message", "关停拦截标志失败0001！");
				}
			}

			if(!signUtil.markEndRequestFlag(dbTran))
			{
				logger.error("关停拦截标志失败0002！");
				resultMap.put("code", "0");
				resultMap.put("message", "关停拦截标志失败0002！");
			}


		}
		else
		{
			logger.error("设置拦截标志失败了！！");
			resultMap.put("code", "0");
			resultMap.put("message", "设置拦截标志失败了！！");
		}

		logger.info("-------end---------进入档案批量文件归档接口结束！");

		JSONObject jsobj = new JSONObject();
		jsobj.putAll(resultMap);

		return jsobj.toString();
	}
}