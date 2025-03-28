package rsmemory.json.miniui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import UserMgr.UserLoginSessionParam;
import UserMgr.UserMgrProcedure;
import basic.BasicListMap;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import htmlTreeMgr.dTreeControl;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import rsmemory.OperatorCtlField;
import rsmemory.RSField;
import rsmemory.RSMemoryMgr;
import systemconfig.systemConfigMgr;

/**
 * MINIUI联结EBS展示RSMEMORY相关内容的主要工具类
 * 
 * @author LiuXin 
 * MiniBindEbsUtil
 * 2019年3月5日
 */
@SuppressWarnings({ "unchecked", "rawtypes" })
public class MiniBindEbsUtil
{
	/**
	 * 获取tree的JSON格式数据
	 * 
	 * @param session
	 * @param sureFlag
	 * @return
	 */
	public static String getTreeJson(HttpServletRequest request, String treeName)
	{
		HttpSession session = request.getSession();

		Map<String, Object> data = new HashMap<String, Object>();

		// 层级查询语句(树的各层可以设置不同的子项资源来源[查询语句])

		String userCode = (String) session.getAttribute("SessionUserCode");
		
		Map sessionValueMap = SessionDefine.getSessionValueMap(session);
		
		// 层级项 (树的各层可以设置不同的子项资源来源)
		Map<String, Object> userLoginParamMap = UserLoginSessionParam.getUserLoginSessionParamMap(session);

		if (BasicStringUtil.isNotNullString(treeName, userCode))
		{
			dTreeControl tree = (dTreeControl) dTreeControl.treeControlMap.get(treeName);
			if (tree != null)
			{
				data.put("isCheckBox", tree.getIsCkeckBox());
				data.put("isAsyTree", tree.getIsAsyTree());
				data.put("isUseRoot", tree.getIsUseRoot());
				data.put("findFieldCode", BasicStringUtil.isNotNullString(tree.getFindFieldCode()));

				Map treeFieldMap = SessionDefine.getSessionFieldMapMap(session, "SessionTreeControlOtherMap", treeName);
				
				if (BasicStringUtil.isNotNullString(tree.getFirstHref()))
				{
					data.put("firstHref", BasicParamString.getParseString(tree.getFirstHref(), sessionValueMap, userLoginParamMap, treeFieldMap));
				}

				if (BasicStringUtil.isNotNullString(tree.getFirstName()))
				{
					data.put("firstName", BasicParamString.getParseString(tree.getFirstName(), sessionValueMap, userLoginParamMap, treeFieldMap));
				}

			}
		}

		return JSONObject.fromObject(data).toString();
	}

	/**
	 * 将RsField转换为MINIUI需要的数据
	 * 
	 * @param rsField
	 * @return
	 */
	private static Map<String, Object> convertRsField(RSField rsField)
	{

		Map<String, Object> temp = new HashMap<String, Object>();
		
		temp.put("fieldIsPrimaryKey", rsField.getFieldIsPrimaryKey());
		temp.put("fieldDbName", rsField.getFieldDbName());
		temp.put("fieldShowName", rsField.getFieldShowName());
		temp.put("fieldAlign", rsField.getFieldAlign());
		temp.put("fieldNeed", rsField.getFieldNeed());
		temp.put("fieldDispShow", rsField.getFieldDispShow());
		temp.put("fieldDispWidth", rsField.getFieldDispWidth());
		temp.put("fieldIsWebEdit", rsField.getFieldIsWebEdit());
		temp.put("fieldIsTotal", rsField.getFieldIsTotal());

		temp.put("fieldIsAdvanceQuery", rsField.getFieldIsAdvanceQuery());
		temp.put("fieldQueryColumnCtl", rsField.getFieldQueryColumnCtl()); // 是否有放大镜查询，默认true
		temp.put("fieldIsBetweenQuery", rsField.getFieldIsBetweenQuery()); // 依次判断是否范围查询

		temp.put("fieldAsyInputName", rsField.getFieldAsyInputName());

		temp.put("fieldOpenWindowURL", rsField.getFieldOpenWindowURL());
		temp.put("fieldIsAllowSort", rsField.getFieldIsAllowSort()); // 是否允许排序
		temp.put("fieldDecimalPlaces", rsField.getFieldDecimalPlaces()); // 小数位数，区分number，并确定小数精度
		temp.put("fieldAsyInputDropDownValue", rsField.getFieldAsyInputDropDownValue()); // 用于增删改的弹框中的级联项

		// 是否有字典文本显示值
		if (BasicStringUtil.isNotNullString(rsField.getFieldMapNameString()) || BasicStringUtil.isNotNullString(rsField.getFieldMapSqlSelectString()))
		{
			temp.put("hasDisplayField", true);
		}

		if (BasicStringUtil.isNotNullString(rsField.getFieldMapNameString()))
		{
			temp.put("fieldMapNameString", rsField.getFieldMapNameString());
		}
		
		if (BasicStringUtil.isNotNullString(rsField.getFieldMapSqlSelectString()))
		{
			temp.put("fieldMapSqlSelectString", rsField.getFieldMapSqlSelectString());
		}
		
		
		
		
		// 波总说EBS中关于数据类型 fieldType 只有 STRING, NUMBER, DATETIME; 如果写DATE，是默认当做STRING处理的
		String fieldType = rsField.getFieldType().toUpperCase(); // 数据类型
		if (rsField.getFieldIsDualNumber())
		{
			fieldType = "NUMBER";
		}
		
		temp.put("fieldType", fieldType);
		temp.put("fieldEditType", rsField.getFieldEditType().toUpperCase());

		// 是否有放大镜查询(如果是基本操作列和文件列，附加字段列也应排除但是在此难以识别)
		if ("ROWOPERATOR".equals(temp.get("fieldDbName")) || "FILE".equals(temp.get("fieldEditType")))
		{
			temp.put("fieldQueryColumnCtl", false);
		}

		return temp;
	}

	/**
	 * 获取单个RSField数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static String getRSFieldData(HttpServletRequest request, String rsmemoryname, String fieldDbName)
	{
		Map<String, Object> data = new HashMap<String, Object>();
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);

			if (rsMgr != null)
			{
				RSField rsField = rsMgr.getRSFieldByFieldDbName(fieldDbName);
//				System.out.println("-------------------------------1--");
//				System.out.println(rsField);
//				System.out.println("-------------------------------2--");
				data = convertRsField(rsField);
			}
		}

		String str = JSONObject.fromObject(data).toString();
		str = convert(str);
		return str;
	}

	/**
	 * 获取RSMEMORY页面的所有组装建造数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static String getRSMemoryBuildData(HttpServletRequest request, String rsmemoryname)
	{
		Map<String, Object> data = new HashMap<String, Object>();
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);

			if (rsMgr != null)
			{
				// 1、准备memory头部相关数据
				Map<String, Object> rsmemoryInfo = new HashMap<String, Object>();
				rsmemoryInfo.put("rsmemoryname", rsmemoryname);
				rsmemoryInfo.put("isHaveReset", rsMgr.getIsHaveReset());
				rsmemoryInfo.put("haveTotalRow", rsMgr.getHaveTotalRow()); // 是否有统计行
				rsmemoryInfo.put("dispHeadName", rsMgr.getDispHeadName());
				rsmemoryInfo.put("debug", systemConfigMgr.getConfigString("debug"));
				data.put("RSMemoryShowName", rsMgr.getRSMemoryShowName()); // Grid显示名

				Map<String, Object> map = null;

				// 2、准备表格显示列的数据
				List<Map<String, Object>> leftRsFields = new ArrayList<Map<String, Object>>();
				Vector<RSField> vec1 = rsMgr.getDispRSField(); // 表格显示列(带顺序)
				for (RSField rsField : vec1)
				{
					leftRsFields.add(convertRsField(rsField));
				}

				List<Map<String, Object>> rightRsFields = new ArrayList<Map<String, Object>>();
				// 隐藏项(所有的减去显示项)
				Vector<RSField> al = rsMgr.getVcRSField();
				for (RSField rsField : al)
				{
					if (!vec1.contains(rsField))
					{
						rightRsFields.add(convertRsField(rsField));
					}
				}
				
				// 3、准备高级查询项显示列的数据===================================================
				List<Map<String, Object>> queryRsFields = new ArrayList<Map<String, Object>>();
				
				// 高级查询项显示列数，优先级  数据库查询结果-->默认2
//				String queryTableCols = BasicStringUtil.isNull(rsMgr.getQueryTableCols(), "2");
//				int maxCols = BasicNumberUtil.getNumber(queryTableCols.split("_")[0]);
//
//				//查询项显示列(估计是 USER_RSMEMORY_FIELDSHOW.QUERY_FIELD || 默认)
//				Vector<RSField> vec3 = rsMgr.getQueryRSField();
//				tempList = new ArrayList<RSField>(); // 去重复
//				for (RSField rsField : vec3)
//				{
//					if (!tempList.contains(rsField) && rsField.getFieldIsAdvanceQuery())
//					{
//						tempList.add(rsField);
//						queryRsFields.add(convertRsField(rsField));
//					}
//				}
//				rsmemoryInfo.put("advanced_col", maxCols);

				// TODO 上面的不用了，直接查询所有高级查询项(无论显隐)
				Vector<RSField> all = rsMgr.getVcRSField();
				for (RSField rsField : all)
				{
					if (rsField.getFieldIsAdvanceQuery())
					{
						queryRsFields.add(convertRsField(rsField));
					}
				}
				// ------------------------------------------------------------------------------

				// 准备memory所有右键菜单的数据
				List<Map<String, Object>> vcOperatorField = new ArrayList<Map<String, Object>>();
				Vector<OperatorCtlField> vec2 = rsMgr.vcOperatorField;
				for (OperatorCtlField oper : vec2)
				{
					map = new HashMap<String, Object>();
					map.put("id", oper.getOperatorId());
					map.put("text", oper.getOperatorName());
					map.put("url", ""); // 现在不需要具体的URL，只是传到前台先实例化占位的
					map.put("iconCls", oper.getOperatorImage());
					map.put("type", oper.getOperatorCtlType());
					map.put("target", oper.getTargetWindow());
					map.put("isOpenWindow", oper.getIsOpenWindow());

					vcOperatorField.add(map);
				}

				map = null;

				// 左键点击和下方操作按钮需要的数据，页面刷出来后再请求获取

				data.put("rsmemoryInfo", rsmemoryInfo);
				data.put("leftRsFields", leftRsFields); // 显示列(详细)
				data.put("rightRsFields", rightRsFields); // 显示列(详细)
				data.put("queryRsFields", queryRsFields); // 高级查询项的列
				data.put("vcOperatorField", vcOperatorField); // 所有右键菜单项

				// 把DEF域的参数传到前台给 ShowPageJsonExecAction 作为加载数据的额外参数
				data.put("rsmemoryOtherValueMap", rsMgr.getRsmemoryOtherValueMap());

			}
		}

		
		String str = JSONObject.fromObject(data).toString();
		str = convert(str);
		return str;
	}

	/**
	 * 获取RSMEMORY表格的组装数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static List<Map<String, Object>> getGridColumnsData(HttpServletRequest request)
	{
		List<Map<String, Object>> leftRsFields = new ArrayList<Map<String, Object>>();
		
		String rsmemoryname = request.getParameter("rsmemoryname");
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);
			if (rsMgr != null)
			{
				Map<String, Object> map = null;

				// 准备表格显示列的数据
				Vector<RSField> vec1 = rsMgr.getDispRSField(); // 表格显示列(带顺序)
				List<RSField> tempList = new ArrayList<RSField>(); // 去重复
				for (RSField rsField : vec1)
				{
					if (!tempList.contains(rsField))
					{
						tempList.add(rsField);
						map = convertRsField(rsField);
						leftRsFields.add(map);
					}
				}

			}
		}
		else
		{
			System.out.println(" ====== rsmemoryname=" + rsmemoryname);
		}

		return leftRsFields;
	}
	
	
	/**
	 * 获取RSMEMORY组合查询数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static Map<String, Object> showCombinedQuery(HttpServletRequest request)
	{
		Map<String, Object> data = new HashMap<String, Object>();

		String rsmemoryname = request.getParameter("rsmemoryname");
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);

			if (rsMgr != null)
			{
				// 高级查询项显示列数，优先级  数据库查询结果-->默认2

				String queryTableCols = BasicStringUtil.isNull(rsMgr.getQueryTableCols(), "2");
				int maxCols = BasicNumberUtil.getNumber(queryTableCols.split("_")[0]);

				// 3、准备高级查询项显示列的数据
				List<Map<String, Object>> queryRsFields = new ArrayList<Map<String, Object>>();

				// 查询项显示列(估计是 USER_RSMEMORY_FIELDSHOW.QUERY_FIELD || 默认)
				Vector<RSField> vec3 = rsMgr.getQueryRSField();
				List<RSField> tempList = new ArrayList<RSField>(); // 去重复
				for (RSField rsField : vec3)
				{
					if (!tempList.contains(rsField) && rsField.getFieldIsAdvanceQuery())
					{
						tempList.add(rsField);
						queryRsFields.add(convertRsField(rsField));
					}
				}

				data.put("advanced_col", maxCols);
				data.put("rsmemoryname", rsmemoryname);
				data.put("queryRsFields", queryRsFields); // 高级查询项的列
			}
		}
		else
		{
			System.out.println(" ====== rsmemoryname=" + rsmemoryname);
		}
		
		return data;
	}
	
	
	/**
	 * 获取当前RSMemory指定的专用页面(参数标识 memoryPage)
	 * 
	 * @param request
	 * @return
	 */
	public static String getRSMemoryCustomPage (HttpServletRequest request)
	{
		RSMemoryMgr rsMgr = null;
		String rsmemoryname = request.getParameter("rsmemoryname");
		if (BasicStringUtil.isNotNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(request.getSession(), rsmemoryname);
			if (rsMgr != null)
			{
				String tt = (String) rsMgr.getRsmemoryOtherValueMap().get("memoryPage");
				if (BasicStringUtil.isNotNullString(tt))
				{
					return tt;
				}
			}
		}

		return null;
	}
	
	/**
	 * 获取RSMEMORY的DEF域数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static String getRSMemoryDefData(HttpServletRequest request, String rsmemoryname)
	{
		Map<String, Object> data = new HashMap<String, Object>();
		RSMemoryMgr rsMgr = null;
		HttpSession localHttpSession = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, rsmemoryname);

			if (rsMgr != null)
			{
				// rsmemoryOtherValueMap
				data = rsMgr.getRsmemoryOtherValueMap();
			}
		}

		String str = JSONObject.fromObject(data).toString();
		str = convert(str);
		return str;
	}

	/**
	 * 获取表格列显隐配置的源数据
	 * 
	 * @param request
	 * @param rsmemoryname
	 * @return
	 */
	public static Map<String, Object> getColumnsConfig(HttpServletRequest request)
	{
		Map<String, Object> data = new HashMap<String, Object>();
		
		
		String rsmemoryname = request.getParameter("rsmemoryname");
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);

			if (rsMgr != null)
			{
				// 准备memory头部相关数据
				Map<String, Object> temp = null;

				// 准备memory所有列的数据
				List<Map<String, Object>> leftRsFields = new ArrayList<Map<String, Object>>();
				List<Map<String, Object>> rightRsFields = new ArrayList<Map<String, Object>>();

				// 显示项(带顺序)
				Vector<RSField> vec1 = rsMgr.getDispRSField();
				for (RSField rsField : vec1)
				{
					temp = new HashMap<String, Object>();
					temp.put("fieldDbName", rsField.getFieldDbName());
					temp.put("fieldShowName", rsField.getFieldShowName());
					leftRsFields.add(temp);
				}

				// 隐藏项(所有的减去显示项)
				Vector<RSField> all = rsMgr.getVcRSField();
				for (RSField rsField : all)
				{
					if (!vec1.contains(rsField))
					{
						temp = new HashMap<String, Object>();
						temp.put("fieldDbName", rsField.getFieldDbName());
						temp.put("fieldShowName", rsField.getFieldShowName());
						rightRsFields.add(temp);
					}
				}
				temp = null;

				data.put("rsmemoryname", rsmemoryname);
				data.put("leftRsFields", leftRsFields);
				data.put("rightRsFields", rightRsFields);
			}
		}
		else
		{
			System.out.println(" ******* rsmemoryname=" + rsmemoryname);
		}
		return data;
	}

	/**
	 * 获取查询项显隐配置的源数据
	 * 
	 * @param request
	 * @return
	 */
	public static Map<String, Object> getQueryColumnsConfig(HttpServletRequest request)
	{
		Map<String, Object> data = new HashMap<String, Object>();
		
		String rsmemoryname = request.getParameter("rsmemoryname");
		RSMemoryMgr rsMgr = null;
		HttpSession session = request.getSession();
		if (!BasicStringUtil.isNullString(rsmemoryname))
		{
			rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(session, rsmemoryname);

			if (rsMgr != null)
			{
				// 准备memory头部相关数据

				Map<String, Object> temp = null;

				// 准备memory所有列的数据
				List<Map<String, Object>> leftRsFields = new ArrayList<Map<String, Object>>();
				List<Map<String, Object>> rightRsFields = new ArrayList<Map<String, Object>>();

				// 当前已显示的高级查询项(带顺序) 
				Vector<RSField> vec1 = rsMgr.getQueryRSField();
				for (RSField rsField : vec1)
				{
					if (rsField.getFieldIsAdvanceQuery())
					{
						temp = new HashMap<String, Object>();
						temp.put("fieldDbName", rsField.getFieldDbName());
						temp.put("fieldShowName", rsField.getFieldShowName());
						leftRsFields.add(temp);
					}
				}

				// 求取隐藏项(从所有列中减去当前已显示的高级查询项)
				Vector<RSField> all = rsMgr.getVcRSField();
				for (RSField rsField : all)
				{
					if (rsField.getFieldIsAdvanceQuery() && !vec1.contains(rsField))
					{
						temp = new HashMap<String, Object>();
						temp.put("fieldDbName", rsField.getFieldDbName());
						temp.put("fieldShowName", rsField.getFieldShowName());
						rightRsFields.add(temp);
					}
				}
				temp = null;

				data.put("rsmemoryname", rsmemoryname);
				data.put("leftRsFields", leftRsFields);
				data.put("rightRsFields", rightRsFields);
				data.put("queryTableCols", BasicStringUtil.isNull(rsMgr.getQueryTableCols(), "2"));
			}
		}
		else
		{
			System.out.println(" ====== rsmemoryname=" + rsmemoryname);
		}
		return data;
	}

	/**
	 * 将链接中的$换为&
	 * 
	 * @param url
	 * @return
	 */
	public static String convert(String url)
	{
		if (BasicStringUtil.isNotNullString(url))
		{
			url = url.replaceAll("\\$", "&");
			url = url.replaceAll("\\'", "\\\\'");
		}
		return url;
	}

	public static String getParam(String url, String paramName)
	{
		if (BasicStringUtil.isNotNullString(url))
		{
			url = url.replaceAll("\\$", "&");

			String mark = paramName + "=";
			if (url.indexOf(mark) >= 0)
			{
				url = url.substring(url.indexOf(mark) + mark.length());
				if (url.indexOf("&") >= 0)
				{
					url = url.substring(0, url.indexOf("&"));
				}
			}
		}
		return url;
	}

	public static String getGroups(HttpServletRequest request)
	{
		Map<String, Object> result = new HashMap<String, Object>();

		String name = null;

		String userId = request.getParameter("ID");
		if (BasicStringUtil.isNotNullString(userId))
		{
			name = DBExecuteMgr.getFirstSQLFieldValue("SELECT NAME FROM USERS WHERE ID = '" + userId + "'");
		}

		String value = "";
		BasicListMap resMap = UserMgrProcedure.GetGroupCode();
		String groupName = null;
		String groupID = null;

		List<Map<String, String>> list = new ArrayList<Map<String, String>>();
		Map<String, String> temp = null;
		if (resMap != null && !resMap.isEmpty())
		{
			Iterator<?> it = resMap.getKeyIterator();
			while (it.hasNext())
			{
				groupID = (String) it.next();
				groupName = (String) resMap.get(groupID);
				temp = new HashMap<String, String>();
				temp.put("id", groupID);
				temp.put("text", groupName);
				list.add(temp);

				if (UserMgrProcedure.UserHaveInGroupProcedure(name, groupName))
				{
					value += "," + groupID;
				}
			}
		}

		result.put("data", list);
		result.put("value", value);

		return JSONObject.fromObject(result).toString();
	}

	public static String getBoxTypes(HttpServletRequest request)
	{

		String groupId = request.getParameter("ID");

		Map<String, Object> result = new HashMap<String, Object>();

		Map<String, Object> allSQL = DBExecuteMgr.ExecuteSelectAllSQL("SELECT BOXTYPE_CODE,BOXTYPE_NAME FROM BASIC_BOX_TYPE");
		Map<String, String> tmpMap = null;
		List<Map<String, String>> list = new ArrayList<Map<String, String>>();

		String value = "";
		String boxType = "";
		String boxName = "";
		for (int i = 1; i < allSQL.size(); i++)
		{
			Map<String, String> temp = new HashMap<String, String>();

			tmpMap = (Map<String, String>) allSQL.get(String.valueOf(i));
			boxType = (String) tmpMap.get("BOXTYPE_CODE");
			boxName = (String) tmpMap.get("BOXTYPE_NAME");

			temp.put("id", boxType);
			temp.put("text", boxName);

			list.add(temp);

			if (DBExecuteMgr.isExistsData("SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE_GROUP WHERE GROUP_ID='" + groupId + "' AND BOXTYPE_CODE='" + boxType + "'"))
			{
				value += "," + boxType;
			}
		}

		result.put("data", list);
		result.put("value", value);

		return JSONObject.fromObject(result).toString();
	}
	

	
}
