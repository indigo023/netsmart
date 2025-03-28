package netsmart.picexif;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

public class GetPicExifEtl implements EtlCustomRunInterface
{
	private static final Logger log = Logger.getLogger("netsmart.picexif.GetPicExifEtl");
	//案卷级调目录级，目录级调文件级
	@Override
	public int etlRun(EtlField etlField)
	{
		int retnum = 0;
		log.info("----获取档案图片Exif信息Etl开始运行----");
		//拿到传过来的数据
		String descStr = etlField.etlRunDesc;
		Map descMap = BasicStringUtil.getParseMapString(descStr);
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		GetPicExifAction getExif = new GetPicExifAction();
		String ajCode = (String) descMap.get("aj_code");
		if(BasicStringUtil.isNullString(ajCode))
		{
			ajCode = dbTran.getFirstSQLFieldValue("select aj_code form loan_main_ajxx where over_flag = '1' and flag > 40 order by create_time");
		}
		if(getExif.getExifData(ajCode))
		{
			retnum = 1;
		}
		else
		{
			retnum = 0;
		}
		return retnum;
	}
	
	
}