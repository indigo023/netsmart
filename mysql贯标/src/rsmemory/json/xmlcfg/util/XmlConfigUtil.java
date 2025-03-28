package rsmemory.json.xmlcfg.util;

import basic.BasicParamString;
import basic.BasicStringUtil;
import basic.basicData.BasicNameValue;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import htmlAsyInputMgr.asyInputControl;
import htmlTreeMgr.dTreeControl;
import net.sf.json.JSONArray;
import rsmemory.RSMemoryMgr;
import rsmemory.grid.extViewStyle;
import rsmemory.queryworkform.QueryWorkFormMgr;
import rsmemory.tooltip.toolTipBuildMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EBS可视化配置的主要工具类
 * 
 * @author LiuXin
 * MiniBindEbsUtil
 * 2019年3月5日
 */
public class XmlConfigUtil
{

	/**
	 * 查询
	 * 
	 * @param request
	 * @param type
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> queryCfgMenuList(HttpServletRequest request, String type)
	{
		StringBuffer sb = new StringBuffer();
		String checkSql = "SELECT * FROM CONFIG_ITEMS_MENU WHERE CODE = '{:CODE}' AND TYPE = '" + type + "' ";
		String insertSql = "INSERT INTO CONFIG_ITEMS_MENU (ID, CODE, NAME, TYPE) VALUES ('{:ID}', '{:CODE}','{:NAME}', '" + type + "')";

		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		Map<String, Object> tempMap = null;

		if ("rsmemory".equals(type))
		{
			extViewStyle tt = null;
			for (Object code : RSMemoryMgr.RSMemoryMgrMap.keySet())
			{
				tt = (extViewStyle) RSMemoryMgr.RSMemoryMgrMap.get(code);

				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", code);
				tempMap.put("NAME", BasicStringUtil.isNull(tt.getDispHeadName(), (String) code));
				list.add(tempMap);
			}
		}
		else if ("basicData".equals(type))
		{
//			NameValueMap 包含 NameValueFieldMap 包含 NameValueAliasFieldMap
			for (Object code : BasicNameValue.NameValueMap.keySet())
			{
				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", code);
				tempMap.put("NAME", code);
				list.add(tempMap);
			}
		}
		else if ("treecontrol".equals(type))
		{
			dTreeControl tt = null;
			for (Object code : dTreeControl.treeControlMap.keySet())
			{
				tt = (dTreeControl) dTreeControl.treeControlMap.get(code);

				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", code);
				tempMap.put("NAME", BasicStringUtil.isNull(tt.getFirstName(), (String) code));
				list.add(tempMap);
			}
		}
		else if ("queryform".equals(type))
		{
			QueryWorkFormMgr tt = null;
			for (Object code : QueryWorkFormMgr.queryWorkFormMap.keySet())
			{
				tt = (QueryWorkFormMgr) QueryWorkFormMgr.queryWorkFormMap.get(code);
				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", code);
				tempMap.put("NAME", BasicStringUtil.isNull(tt.getQueryWorkFormName(), (String) code));
				list.add(tempMap);
			}
		}
		else if ("asyInputField".equals(type))
		{
			for (Object code : asyInputControl.asyInputControlMap.keySet())
			{
//				tt = (asyInputField) asyInputControl.asyInputControlMap.get(code);
				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", code);
				tempMap.put("NAME", code);
				list.add(tempMap);
			}
		}
		else if ("toolTipField".equals(type))
		{
			rsmemory.tooltip.toolTipField toolTipField = null;
			for (Object code : toolTipBuildMgr.toolTipVector)
			{
				toolTipField = (rsmemory.tooltip.toolTipField) code;
				tempMap = new HashMap<String, Object>();
				tempMap.put("CODE", toolTipField.getId());
				tempMap.put("NAME", toolTipField.getToolTipName());
				list.add(tempMap);
			}
		}

		System.out.println("xml可视化当前内存中："+ type + ":" + list.size());

		String sql = null;
		for (Map<String, Object> map : list)
		{
			sql = BasicParamString.getParseString(checkSql, map);

			if (DBExecuteMgr.isNotExistsData(sql))
			{
				String id = databaseIDMgr.getFieldNextValue(new DBExecuteTranMgr("XmlConfigAjax"), "CONFIG_ITEMS_MENU", "ID", "always", "0");
				map.put("ID", id);

				sql = BasicParamString.getParseString(insertSql, map);

				if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL(sql))
				{
					System.out.println("XML可视化配置，新增" + type + "[" + map.get("CODE") + "]失败！");
					break;
				}
			}
			sb.append("'" + map.get("CODE") + "',");
		}
		String codeRange = sb.toString();
		if (BasicStringUtil.isNotNullString(codeRange))
		{
			codeRange = codeRange.substring(0, codeRange.length() - 1);
		}
		else
		{
			codeRange = "''";
		}

		// 不在目前范围内的统统删掉
		sql = "DELETE FROM CONFIG_ITEMS_MENU WHERE TYPE = '" + type + "' AND CODE NOT IN (SELECT CODE FROM(SELECT CODE FROM CONFIG_ITEMS_MENU WHERE CODE IN (" + codeRange + ") OR CODE LIKE 'DIR%') AS A)";
		DBExecuteMgr.ExecuteUpdateSQL(sql);

		sql = "SELECT ID, PARENT_ID, NAME, CODE, ITEM_ORDER, TYPE FROM CONFIG_ITEMS_MENU WHERE TYPE='" + type + "' ORDER BY ITEM_ORDER ASC  ";
		return DBExecuteMgr.ExecuteSelectAllSQL2List(sql);
	}

	public static boolean saveCfgMenuList(String data, String type)
	{

		String checkSql = "SELECT * FROM CONFIG_ITEMS_MENU WHERE CODE = '{:CODE}' AND TYPE = '" + type + "' ";
		String insertSql = "INSERT INTO CONFIG_ITEMS_MENU (ID, PARENT_ID, CODE, NAME, ITEM_ORDER, TYPE) VALUES ('{:ID}', '{:PARENT_ID}', '{:CODE}','{:NAME}','{:ITEM_ORDER}', '"
				+ type + "')";
		String updateSql = "UPDATE CONFIG_ITEMS_MENU SET PARENT_ID='{:PARENT_ID}', NAME='{:NAME}', ITEM_ORDER='{:ITEM_ORDER}' WHERE CODE = '{:CODE}' AND TYPE = '" + type + "' ";

		if (BasicStringUtil.isNullString(data))
		{
			return false;
		}

		StringBuffer sb = new StringBuffer();

		@SuppressWarnings("unchecked")
		List<Map<String, String>> list = JSONArray.fromObject(data);
		Map<String, String> map = null;
		for (int i = 0; i < list.size(); i++)
		{
			map = list.get(i);
			map.put("ITEM_ORDER", i + "");

			if (DBExecuteMgr.isNotExistsData(BasicParamString.getParseString(checkSql, map)))
			{
				if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, map)))
				{
					System.out.println("rsmemory配置列表新增memory失败！");
					return false;
				}
			}
			else
			{
				if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, map)))
				{
					System.out.println("rsmemory配置列表更新memory失败！");
					return false;
				}
			}

			sb.append(map.get("ID") + ",");
		}
		sb.append("-1");

		DBExecuteMgr.ExecuteUpdateSQL("DELETE FROM CONFIG_ITEMS_MENU WHERE TYPE = '" + type + "' AND ID NOT IN (" + sb.toString() + ")");
		return true;
	}

	public static boolean outputFile(String content, String filePath, String fileEncode)
	{
		try
		{
			if (BasicStringUtil.isNotNullString(content, filePath))
			{

				OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(filePath), fileEncode);
//				BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(filePath));
				out.write(content);
				out.flush();
				out.close();

				return true;
			}
		} catch (IOException e)
		{
			e.printStackTrace();
		}

		return false;
	}

	
}
