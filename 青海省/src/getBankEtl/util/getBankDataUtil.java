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
				if (("905xxxxxx".equals(urlMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord)))
				{
					AESUtils aes = new AESUtils();

					data = "<?xml version='1.0' encoding='utf-8'?><root><head><transcode>100001</transcode></head><body><bankSer>" + (String) tmpMap.get("BANK01") + "</bankSer><bankAmt>" + (String) tmpMap.get("BANK03") + "</bankAmt></body></root>";

					data = aes.encrypt(passWord, data);
				} else if (("901xxxx".equals(urlMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord)))
				{
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));

					JSONObject jsonObject = JSONObject.fromObject(dataMap);
					data = jsonObject.toString();

					logger.info("����ǰdata��" + data);

					bankAesCbcUtil aescbc = new bankAesCbcUtil();
					data = aescbc.encrypt(data, passWord);
					logger.info("----���ܺ�" + data);
				} else if (("902xxxxx".equals(urlMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord)))
				{
					AESUtils aes = new AESUtils();

					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));

					data = JSONObject.fromObject(dataMap).toString();

				}
				// 631 �����С� ҵ��ϵͳ˵��ֻҪ��63��ͷ�����б�ţ����ǹ��еġ�
//				else if (((String) urlMap.get("BANK_CODE")).startsWith("63"))
				else if (((String) urlMap.get("BANK_CODE")).startsWith("102000"))
				{
					logger.info("--�������в�����ȡ---");
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));

					data = JSONObject.fromObject(dataMap).toString();
				}
				// 601 �����С�
//				else if (((String) urlMap.get("BANK_CODE")).startsWith("60")  && (BasicStringUtil.isNotNullString(passWord)) )
				else if (((String) urlMap.get("BANK_CODE")).startsWith("105000")  && (BasicStringUtil.isNotNullString(passWord)) )
				{
					logger.info("--���в�����ȡ����---");
					data = getSendBankData(tmpMap, data, passWord);
					
				}
				else if (((String) urlMap.get("BANK_CODE")).startsWith("69"))
				{
					logger.info("--�й����в�����ȡ---");
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));
					
					Map newMap = new HashMap();
					newMap.put("dataStr", dataMap);
					data = JSONObject.fromObject(newMap).toString();
					
				}
				else
				{
					logger.info("--���е����У���׼�ӿڲ�������ȡ---�����д��룺"+urlMap.get("BANK_CODE"));
					Map dataMap = new HashMap();
					dataMap.put("bank01", (String) tmpMap.get("BANK01"));
					dataMap.put("bank03", (String) tmpMap.get("BANK03"));
					dataMap.put("bank04", (String) tmpMap.get("BANK04"));
					dataMap.put("bank05", (String) tmpMap.get("BANK05"));
					
					Map newMap = new HashMap();
					newMap.put("dataStr", dataMap);
					data = JSONObject.fromObject(newMap).toString();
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
		logger.info("��������Ϊ��"+password);
		
		String content = data;
		
		// ����
		System.out.println("����ǰ��" + content);
		byte[] encode = JianHangAesUtil.encrypt(content, password);
		// �������,��ת��16���Ƶ��ַ������������ױ���
		String code = JianHangAesUtil.parseByte2HexStr(encode);
		System.out.println("�����ַ�����" + code);
		
		return code;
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
