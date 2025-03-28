package netsmart.lijuan;

import basic.BasicDateUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import netsmart.lijuan.service.LijuanService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({ "/netsmart/lijuan/lijuanController" })
public class LijuanController
{

	private final Logger logger = Logger.getLogger(LijuanController.class.getName());

//	// 这个是创建卷号。
//	@RequestMapping(value = { "/createJuanHao" }, produces = { "application/json;charset=UTF-8" })
//	@ResponseBody
//	public String createJuanHao(HttpServletRequest request)
//	{
//		trycreateJuanHao
//		{
//			String user = (String) request.getSession().getAttribute("SessionUserCode");
////			String ljId = (String) request.getParameter("LJ_ID");
//			String quanZong = (String) request.getParameter("QUAN_ZONG");
//			String daml = (String) request.getParameter("DAML");
//			String daYear = (String) request.getParameter("DA_YEAR");
//			String saveTime = (String) request.getParameter("SAVE_TIME");
//			String anjuanCode = (String) request.getParameter("ANJUAN_CODE");
//			String jgdm = (String) request.getParameter("BRANCH_CODE");
//			String desc = (String) request.getParameter("LJ_DESC");
//			String bookData = (String) request.getParameter("bookData");
//			JSONArray jsonArray = JSONArray.fromObject(bookData);
////            List<Map<String, String>> bookDatas = JSONArray.toArray(jsonArray);
//			Object[] bookDatas = jsonArray.toArray();
//			Map resultMap = null;
//			if (BasicStringUtil.isNotNullString(quanZong, daml, daYear) && BasicStringUtil.isNotNullString(saveTime, anjuanCode, user, jgdm))
//			{
//				LijuanService ls = new LijuanService();
//				resultMap = ls.createLijuan(quanZong, daml, daYear, saveTime, anjuanCode, user, jgdm, desc, bookDatas);
//			} else
//			{
//				logger.info("创建卷号时，前端传递的参数为空！");
//			}
//
//			return JSONObject.fromObject(resultMap).toString();
//		} catch (Exception e)
//		{
//			e.printStackTrace();
//			logger.error("接收参数处理异常", e);
//		}
//		return null;
//	}

	// 这个是，将多笔档案组成一卷。
	@RequestMapping(value = { "/liJuan" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String lijuan(HttpServletRequest request)
	{
		try
		{
//			String allData = request.getParameter("linkAjcode");
//			List dataList = JSONArray.fromObject(allData);

			Map resultMap = new HashMap();
			String ajCodeData = request.getParameter("ajCodeData");
			String ljid = request.getParameter("LJID");

			LijuanService ls = new LijuanService();
//            if (ls.getLijuanData(ajCodeData, ljid)) {
//                resultMap.put("flag", true);
//                resultMap.put("message", "操作成功！");
//                logger.info("立卷操作成功！");
//            } else {
//                resultMap.put("flag", false);
//                resultMap.put("message", "操作失败！");
//                logger.error("立卷操作失败了！");
//            }

			return JSONObject.fromObject(ls.getLijuanData(ajCodeData, ljid)).toString();

		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("接收参数处理异常", e);
		}
		return null;
	}

	// 这个是，封卷。
	@RequestMapping(value = { "/fengJuan" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String fengJuan(HttpServletRequest request)
	{
		try
		{
			Map resultMap = new HashMap();
			String ljid = request.getParameter("LJID");
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

			if (dbTran.isExistsData("select dang_hao from loan_main_ajxx where dang_hao ='" + ljid + "' "))
			{
				if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_lj_info set LJ_FLAG ='10' where lj_id ='" + ljid + "' and lj_flag='0' "))
				{
					resultMap.put("flag", "true");
					resultMap.put("message", "封卷成功！");
					logger.info("封卷操作成功！");
				} else
				{
					resultMap.put("flag", "false");
					resultMap.put("message", "封卷操作失败，只能操作未封装的卷！");
					logger.error("封卷操作失败了！");
				}
			} else
			{
				resultMap.put("flag", "false");
				resultMap.put("message", "该卷中未装入档案，不允许封卷！");
				logger.error("该卷中未装入档案，不允许封卷！");
			}

			return JSONObject.fromObject(resultMap).toString();

		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("接收参数处理异常", e);
		}
		return null;
	}

	// 这个是，解封卷。
	@RequestMapping(value = { "/jieFengJuan" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String jieFengJuan(HttpServletRequest request)
	{
		try
		{
			Map resultMap = new HashMap();
			String ljid = request.getParameter("LJID");
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

			if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_lj_info set LJ_FLAG ='0' where lj_id ='" + ljid + "' and lj_flag ='10' "))
			{
				resultMap.put("flag", "true");
				resultMap.put("message", "解封卷成功！");
				logger.info("解封卷操作成功！");
			} else
			{
				resultMap.put("flag", "false");
				resultMap.put("message", "该卷可能已装盒，解封卷操作失败！");
				logger.error("该卷可能已装盒，解封卷操作失败！");
			}

			return JSONObject.fromObject(resultMap).toString();

		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("接收参数处理异常", e);
		}
		return null;
	}

	// 卷号装盒
	@RequestMapping(value = { "/juanHaoZHuangHe" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String juanghaoZhuanghe(HttpServletRequest request)
	{
		try
		{
			Map resultMap = new HashMap();
			String ljidData = request.getParameter("ljidData");
			String boxId = request.getParameter("BOX_ID");

			LijuanService ls = new LijuanService();
//            if (ls.lijuanZhuangheData(ljidData, boxId)) {
//                resultMap.put("flag", true);
//                resultMap.put("message", "以卷装盒操作成功！");
//                logger.info("以卷装盒操作成功！");
//            } else {
//                resultMap.put("flag", false);
//                resultMap.put("message", "以卷装盒操作失败！");
//                logger.error("以卷装盒操作失败了！");
//            }
//
//            return JSONObject.fromObject(resultMap).toString();
			return JSONObject.fromObject(ls.lijuanZhuangheData(ljidData, boxId)).toString();
		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("接收参数处理异常", e);
		}
		return null;
	}

//    // 这个是获取 页面操作的卷规则数据。
//    @RequestMapping(value = { "/createJuanHaoRule" }, produces = { "application/json;charset=UTF-8" })
//    @ResponseBody
//    public String createJuanHaoRule(HttpServletRequest request)
//    {
//////    [
////// 		{"order":"1","text":"全宗号","name":"QUAN_ZONG"},
////// 		{"order":"2","text":"档案门类"},{"name":"DAML"},
////// 		{"order":"3","text":"年度","name":"DA_YEAR"},
////// 		{"order":"4","text":"保管期限","name":"SAVE_TIME"},
////// 		{"order":"5","text":"机构代码","name":"BRANCH_CODE"},
////// 		{"order":"6","text":"案卷号","name":"ANJUAN_CODE"}
////// 	]
//
//        try
//        {
//            String user = (String) request.getSession().getAttribute("SessionUserCode");
//            String juanType = request.getParameter("juan_type");
//            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
//            if (BasicStringUtil.isNullString(juanType))
//            {
//                juanType = dbTran.getFirstSQLFieldValue("select juan_type from basic_branch_info where code =    (select branch_code from users where name ='" + user + "')");
//            }
//
//
//            Map resultMap = new HashMap();
//            List list = new ArrayList();
//            String selSql = "select item_order,text,name from archive_regulation where aj_type = '" + juanType + "' order by item_order";
//            Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
//            if (allMap.size() > 1)
//            {
//                for (int i = 1; i < allMap.size(); i++)
//                {
//                    Map tempMap = new HashMap();
//                    tempMap = (Map) allMap.get(String.valueOf(i));
//                    list.add(tempMap);
//                }
//            } else
//            {
//                logger.error("未配置卷号生成规则！");
//            }
//
//            JSONArray jso = JSONArray.fromObject(list);
//            return jso.toString();
//        } catch (Exception e)
//        {
//            e.printStackTrace();
//            logger.error("程序处理未知异常", e);
//        }
//        return null;
//    }

	// 这个是获取 页面操作的卷规则数据。
	@RequestMapping(value = { "/createWebJuanHaoRule" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String createWebJuanHaoRule(HttpServletRequest request)
	{
////    [
//// 		{"order":"1","text":"全宗号","name":"QUAN_ZONG","value":"2222"},
//// 		{"order":"2","text":"档案门类"},{"name":"DAML"},
//// 		{"order":"3","text":"年度","name":"DA_YEAR"},
//// 		{"order":"4","text":"保管期限","name":"SAVE_TIME"},
//// 		{"order":"5","text":"机构代码","name":"BRANCH_CODE"},
//// 		{"order":"6","text":"案卷号","name":"ANJUAN_CODE"}
//// 	]

		try
		{
			String userCode = (String) request.getSession().getAttribute("SessionUserCode");
			// 前台字段获取到的 类型数据。
			String juanType = request.getParameter("juan_type");
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
			// 根据前台类型字段获取到的数据，我们获取实际的业务类型。根据实际情况考虑，传递的类型，就是档号规则表中的类型。可直接使用。

			// 根据类型，获取年度、全宗、保管期限、机构代码。
			Map juanhaoRuleMap = new HashMap();
			String quanzong = dbTran.getFirstSQLFieldValue("select regu_desc from archive_regulation where aj_type='"+juanType+"' and name ='QUAN_ZONG' ");
			String branchCode = dbTran.getFirstSQLFieldValue("select branch_code from users where name ='" + userCode + "'");
			//saveTime=1
			String saveTime = dbTran.getFirstSQLFieldValue("select WS_TYPE from basic_box_type where BOXTYPE_CODE = '" + juanType + "'");
			//将保存期限code转换为save_code，及1转换为Y
			String bcsj=dbTran.getFirstSQLFieldValue("select SAVE_CODE FROM cnf_doc_savetime WHERE CODE='" + saveTime + "'");
			//将传过来的juan_type 003 代码转换成type_code=ZY.GD
			String juanType1103 = dbTran.getFirstSQLFieldValue("SELECT TYPE_CODE FROM basic_box_type WHERE BOXTYPE_CODE= '" + juanType + "'");

			juanhaoRuleMap.put("QUAN_ZONG", quanzong);
			juanhaoRuleMap.put("DAML", juanType1103);
			//juanhaoRuleMap.put("DAML", juanType);
			juanhaoRuleMap.put("DA_YEAR", BasicDateUtil.getCurrentYearString());
			//juanhaoRuleMap.put("SAVE_TIME", saveTime);
			juanhaoRuleMap.put("SAVE_TIME", bcsj);
			juanhaoRuleMap.put("BRANCH_CODE", branchCode);

			// 下面开始根据类型，查找数据。
			Map resultMap = new HashMap();
			List list = new ArrayList();
			String selSql = "select item_order,text,name from archive_regulation where aj_type = '" + juanType + "' and  regu_type is null order by item_order";
			Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
			if (allMap.size() > 1)
			{
				for (int i = 1; i < allMap.size(); i++)
				{
					Map tempMap = new HashMap();
					tempMap = (Map) allMap.get(String.valueOf(i));
					String value = (String) juanhaoRuleMap.get((String) tempMap.get("NAME"));
					tempMap.put("value", value);
					list.add(tempMap);
				}
			} else

			{
				logger.error("未配置卷号生成规则！");
			}

			JSONArray jso = JSONArray.fromObject(list);
			return jso.toString();
		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("程序处理未知异常", e);
		}
		return null;
	}

	// 这个是网页上初始创建卷号。
	@RequestMapping(value = { "/createJuanHao" }, produces = { "application/json;charset=UTF-8" })
	@ResponseBody
	public String createJuanHao(HttpServletRequest request)
	{
		try
		{

			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
			String user = (String) request.getSession().getAttribute("SessionUserCode");
			String quanZong = (String) request.getParameter("QUAN_ZONG");
			String daml = (String) request.getParameter("DAML");
			String daYear = (String) request.getParameter("DA_YEAR");
			String saveTime = (String) request.getParameter("SAVE_TIME");
			String branchCode = (String) request.getParameter("BRANCH_CODE");

			String ajtm = (String) request.getParameter("AJTM");
			String zrz = (String) request.getParameter("ZRZ");
			String wh = (String) request.getParameter("WH");
			String wjrq = (String) request.getParameter("WJRQ");


			//String damlCode = dbTran.getFirstSQLFieldValue("select type_code from basic_box_type where boxtype_code ='"+daml+"'");
			//saveTime = dbTran.getFirstSQLFieldValue("select SAVE_CODE from CNF_DOC_SAVETIME where code ='"+saveTime+"'");

			String daml2=dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type where type_code ='"+daml+"'");


			Map dataMap = new HashMap();
			//dataMap.put("doc_type", daml);
			dataMap.put("doc_type", daml2);
			//dataMap.put("DAML", damlCode);
			dataMap.put("DAML", daml);
			dataMap.put("AJ_BRANCH", branchCode);
			dataMap.put("AJ_YEAR", daYear);
			dataMap.put("AJ_SAVETIME", saveTime);
			Map lijuanMap = lijuanCreateJuanHao(dataMap,dbTran);
			String lijuanJuanhao = (String) lijuanMap.get("danghao");
			String fieldNameOrder = (String) lijuanMap.get("field_name_order");
			String anjuanHao =  (String) lijuanMap.get("anjuan_hao");
			String desc = (String) request.getParameter("LJ_DESC");
			String bookData = (String) request.getParameter("bookData");
			logger.info("册信息为："+bookData);
			Object[] bookDatas = null;
			if(BasicStringUtil.isNotNullString(bookData))
			{
				JSONArray jsonArray = JSONArray.fromObject(bookData);
				bookDatas = jsonArray.toArray();
			}

			Map resultMap = null;
			LijuanService ls = new LijuanService();
			//resultMap = ls.createLijuan(quanZong, daml, daYear, saveTime,  user, branchCode, desc, bookDatas, lijuanJuanhao,fieldNameOrder,anjuanHao);
			resultMap = ls.createLijuan(quanZong, daml2, daYear, saveTime,  user, branchCode, desc, bookDatas, lijuanJuanhao,fieldNameOrder,anjuanHao,ajtm,zrz,wh,wjrq);
			if(resultMap != null)
			{
				resultMap.put("flag", "true");
			}
			else
			{
				resultMap.put("flag", "false");
			}


			return JSONObject.fromObject(resultMap).toString();
		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("接收参数处理异常", e);
		}
		return null;
	}

	private Map lijuanCreateJuanHao(Map dataMap, DBExecuteTranMgr dbTran)
	{
		Map datamsg = dbTran.ExecuteSelectAllSQL("select regu_desc,regu_class,class_desc,regu_type,name from archive_regulation where aj_type = '" + dataMap.get("doc_type") + "' order by item_order");
		logger.info("获取到的datamsg为：" + datamsg);

		String danghao = "";
		String fieldNameOrder = "";
		String anjuanCode = "";
		if (dbTran.beginTran())
		{
			boolean dbFlag = false;
			Map regFieldMap = null;
			if (datamsg.size() > 1)
			{
				for (int i = 1; i < datamsg.size(); i++)
				{
					regFieldMap = (Map) datamsg.get(String.valueOf(i));
					logger.info("regFieldMap:" + regFieldMap);
					String regField = (String) regFieldMap.get("REGU_DESC");
					logger.info("获取到的第" + i + "个字段为：" + regField);


					if(BasicStringUtil.isNotNullString(fieldNameOrder))
					{
						fieldNameOrder = fieldNameOrder +"||"+ regFieldMap.get("NAME");
					}
					else
					{
						fieldNameOrder = (String) regFieldMap.get("NAME");
					}

					// 判断该字段是否最后的自增字段
					String reguType = (String) regFieldMap.get("REGU_TYPE");
					if ("1".equals(reguType))
					{
						// 用map替换档号中的取值
						danghao = BasicParamString.getParseString(danghao, dataMap);
						// 先判断ARCHIVE_FIELD_IDINFO表中有没有跟目前档号相同前缀的剩余的号
						String selsql = "select fieldid from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' order by fieldid";
						logger.info("查询语句为：" + selsql);
						String fieldid = dbTran.getFirstSQLFieldValue(selsql);
						logger.info("获取到的fielddesc为：" + fieldid);
						if (BasicStringUtil.isNotNullString(fieldid))
						{
							if (dbTran.ExecuteUpdateOnlyoneSQL("delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' "))
							{
								logger.info("数据处理成功！");
								anjuanCode = fieldid;
								danghao = danghao + fieldid;
								logger.info("网页端生成的档号为：" + danghao);
							} else
							{
								logger.error("删除临时档号存储表的数据失败了！" + "delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ");
								dbFlag = false;
								break;
							}
						} else
						{
							// 取自增位数
							String classDesc = (String) regFieldMap.get("CLASS_DESC");
							String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);

							anjuanCode =  BasicStringUtil.fillLeftString(nextValue, Integer.valueOf(classDesc), "0");

							danghao = danghao + anjuanCode;
							logger.info("自增档号为："+danghao);
							dbFlag = true;
						}
					} else
					{
						danghao = danghao + regField;
					}
				}

				if (dbFlag)
				{
					logger.info("档号生成结束了，数据库提交！");
					dbTran.commitTran();
				} else
				{
					logger.info("档号生成失败了，数据库回滚！");
					dbTran.roolbackTran();
				}
			} else
			{
				logger.error("查询到archive_regulation表中没有配置该业务类型，请先进行配置！");
			}
		}
		else
		{
			logger.error("开启数据库事物是变了！");
		}

		logger.info("通过档号生成函数，创建的档号为："+danghao);
		Map retMap = new HashMap();
		retMap.put("danghao", danghao);
		retMap.put("field_name_order", fieldNameOrder);
		retMap.put("anjuan_hao", anjuanCode);
		return retMap;
	}
}
