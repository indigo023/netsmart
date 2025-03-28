package storeMgr.doccreate.jnxxcreate;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateField;
import storeMgr.doccreate.docJnxxCreateInterface;

import java.util.Arrays;
import java.util.Map;

public class DocJnxxCreate implements docJnxxCreateInterface
{
	Logger logger = Logger.getLogger(getClass());

	@Override
	public boolean paramExecute(docAjxxJnxxCreateField field)
	{
		boolean bRet = false;

		logger.info("SELECT * FROM TQYW_FC WHERE YWLSH='" + field.reqMap.get("imageid") + "' AND YWLXDM='" + field.reqMap.get("ywlxdm") + "' AND YWHJBH='" + field.reqMap.get("ywhjbh") + "'");
		Map fieldMap = field.dbTran.getSelectSQLFieldMap("SELECT * FROM TQYW_FC WHERE YWLSH='" + field.reqMap.get("imageid") + "' AND YWLXDM='" + field.reqMap.get("ywlxdm") + "' AND YWHJBH='" + field.reqMap.get("ywhjbh") + "'");

		// 从字段的jnxxMap中获取自定义描述
		String customDesc = (String) field.jnxxMap.get("CUSTOM_DESC");
		// 检查自定义描述是否为空
		if (BasicStringUtil.isNotNullString(customDesc))
		{
			// 将自定义描述按分号分割成字段数组
			String[] allField = customDesc.split(";");
			String[] split = null;
			String key = "";
			String desVal = "";
			String reqVal = "";
			// 遍历所有字段
			for (int i = 0; i < allField.length; i++)
			{
				// 将每个字段按等号分割成键值对
				split = allField[i].split("=");
				key = split[0];
				desVal = split[1];

				// 记录键值对信息
				logger.info(key + ":" + desVal);

				// 从fieldMap中获取对应键的值
				reqVal = (String) fieldMap.get(key);
				// 记录获取的值
				logger.info(key + ":" + reqVal);

				// 将描述值按逗号分割成数组
				String[] split2 = desVal.split(",");
				// 检查fieldMap中的值是否包含在描述值数组中
				if (Arrays.asList(split2).contains(reqVal))
				{
					bRet = true;
				}
				else
				{
					bRet = false;
					// 如果不包含，则终止循环
					break;
				}
			}
		}


		return bRet;
	}
}