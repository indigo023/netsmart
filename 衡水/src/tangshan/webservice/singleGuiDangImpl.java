package tangshan.webservice;

import org.apache.log4j.Logger;

import javax.activation.DataHandler;

public class singleGuiDangImpl implements singleGuiDang
{
	public static final Logger logger = Logger.getLogger(singleGuiDangImpl.class.getName());

	public String guiDangSingleFile(String ywlsh, String businessCode, DataHandler dataHandler)
	{
		logger.info("-------start---------进入档案单个文件归档接口！");
		singleGuiDangImplUtil signUtil = new singleGuiDangImplUtil();
		String retStr = signUtil.getGuiDangResult(ywlsh, businessCode, dataHandler);
		logger.info("-------end---------进入档案单个文件归档接口结束！");
		return retStr;

	}
}