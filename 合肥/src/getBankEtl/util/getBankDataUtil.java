package getBankEtl.util;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class getBankDataUtil
{
	private final Logger logger = Logger.getLogger(getBankDataUtil.class.getName());

	public Map getBankUrlData(DBExecuteTranMgr dbTran, Map tmpMap)
	{
		Map urlMap = dbTran.getSelectSQLFieldMap("SELECT BANK_URL,BANK_CODE,PASSWORD FROM BASIC_BANK_URL_INFO WHERE BANK_CODE ='" + (String) tmpMap.get("BANK_CODE") + "'");

		logger.info("-----------urlMap:" + urlMap);
		if ((urlMap != null) && (urlMap.size() > 0))
		{
			String data = "";

			
			if (BasicStringUtil.isNotNullString((String) urlMap.get("BANK_CODE")))
			{
				String passWord = (String) urlMap.get("PASSWORD");
				if (((String) urlMap.get("BANK_CODE")).startsWith("jianhang") )
				{
					logger.info("--���в�����ȡ---");
					data = getSendBankData(tmpMap, data, passWord);
				}
				else if (((String) urlMap.get("BANK_CODE")).startsWith("69"))
				{
					logger.info("--�ĳ�--�й����в�����ȡ---");
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));
					
					Map newMap = new HashMap();
					newMap.put("dataStr", dataMap);
					data = JSONObject.fromObject(newMap).toString();
					logger.info("�ӿڵ��ã�����Ϊ��"+data);
				}
				else
				{
					logger.info("ͨ�ýӿڴ��Σ�-----");
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));
					Map newMap = new HashMap();
					newMap.put("dataStr", dataMap);
					data = JSONObject.fromObject(newMap).toString();
					
					logger.info("�ӿڵ��ã�����Ϊ��"+data);
				}
				
				urlMap.put("DATA", data);
			} else
			{
				logger.error("�ӵ����������ñ��У���ȡ����BANK_CODEΪ�գ�" + urlMap);
			}

		}
		return urlMap;
	}

	
	private String getSendBankData(Map tmpMap, String data, String password)
	{
		Map dataMap = new HashMap();
		dataMap.put("bank01", (String) tmpMap.get("BANK01"));
		dataMap.put("bank03", (String) tmpMap.get("BANK03"));
		dataMap.put("bank04", (String) tmpMap.get("BANK04"));
		dataMap.put("bank05", (String) tmpMap.get("BANK05"));
		
		Map newMap = new HashMap();
		newMap.put("dataStr", dataMap);
		data = JSONObject.fromObject(newMap).toString();
		
		logger.info("�ӿڵ��ã�����ǰ�Ĵ���Ϊ��"+data);
		
		
		/**
		 * �ĳǽ��У���ʱ�����ܡ�
		 */
//		logger.info("��������Ϊ��"+password);
//		String content = data;
//		// ����
//		System.out.println("����ǰ��" + content);
//		byte[] encode = JianHangAesUtil.encrypt(content, password);
//		// �������,��ת��16���Ƶ��ַ������������ױ���
//		String code = JianHangAesUtil.parseByte2HexStr(encode);
//		System.out.println("�����ַ�����" + code);
//		return code;
		
		
		return data;
		
	}
	
	
	
	public String getBankDataAse(String resultData, Map urlDataMap)
	{
		String passWord = (String) urlDataMap.get("PASSWORD");
		if (("xxxxx905".equals(urlDataMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord)))
		{
			AESUtils aes = new AESUtils();
			resultData = aes.desCrypt(passWord, resultData);
		} else if (("xxxx901".equals(urlDataMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord)))
		{
			bankAesCbcUtil aescbc = new bankAesCbcUtil();
			resultData = aescbc.desEncrypt(resultData, passWord);
		}  else
		{
			resultData = resultData;
			logger.info("���ݱ��У�passWord����Ϊ�գ��������");
		}
		
		
		
		return resultData;
	}

	public Map getMapFromStr(String resultData)
	{
		Map<String, Object> dataMap = JSONObject.fromObject(resultData);

		return dataMap;
	}
}
