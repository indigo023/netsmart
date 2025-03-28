package tangshan.webservice;

import org.apache.log4j.Logger;

import javax.activation.DataHandler;

public class reuseDzdaImpl implements reuseDzda
{
	public static final Logger logger = Logger.getLogger(reuseDzdaImpl.class.getName());

	@Override
	public DataHandler offerReuseDzda(String field01, String businessCode)
	{
		logger.info("-------start---------进入档案档案复用接口！");
		logger.info("----------field01:"+field01+";businessCode:"+businessCode);
		reuseDzdaImplUtil redzdaUtil = new reuseDzdaImplUtil();
		DataHandler dataHandler = redzdaUtil.getReuserDzdaResult(field01, businessCode);
		logger.info("-------end---------进入档案档案复用接口结束！");
		return dataHandler;
	}
}