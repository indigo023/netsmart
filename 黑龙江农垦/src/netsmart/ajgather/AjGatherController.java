package netsmart.ajgather;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import net.sf.json.JSONObject;
import netsmart.ajgather.service.AjGatherService;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import rsmemory.RSMemoryCreateMap;
import rsmemory.RSMemoryMgr;
import rsmemory.RSMemoryMgrOperatorFunction;
import storeMgr.docindex.docGetDefineRSMemory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.*;

/**
 * 案卷采集
 *
 * @author LiuXin
 * AjGatherController
 * 2021年2月24日
 */
@Controller
@RequestMapping(value="/netsmart/ajgather/AjGatherController")
public class AjGatherController {

	/**
	 * 案卷和目录组合提交
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/mergeAdd", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String mergeAdd (HttpServletRequest request) throws IOException
	{
		String jsonData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8);

		Map<String, Object> res = new AjGatherService().mergeAdd(jsonData, request);

		return JSONObject.fromObject(res).toString();
	}

	/**
	 * 案卷和目录组合提交
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value="/getDirectoryByAjType", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String getDirectoryByAjType (HttpServletRequest request) throws IOException
	{
		// 1、组织树形数据(含chidren)
		Map<String, Object> res = new HashMap<String, Object>();

		String ajType = request.getParameter("ajType");
		String ajCode = request.getParameter("ajCode");
		if (BasicStringUtil.isNotNullString(ajType)) {

			List<Map<String, Object>> data = new LinkedList<>();

			Map<String, List<Map<String, Object>>> temp1 = new LinkedHashMap<>();
			String mark = null;
			List<Map<String, Object>> list = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT * FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '"+ajType+"' order by ITEM_ORDER");
			for (Map<String, Object> map : list) {
				mark = (map.get("AJ_DESC") + "").split("/")[0];
				System.out.println("---mark---"+mark);
				if (!temp1.containsKey(mark)) {
					temp1.put(mark, new ArrayList<Map<String, Object>>());
				}
				temp1.get(mark).add(map);
			}

			System.out.println("temp1"+temp1);
			for (String mark1 : temp1.keySet()) {
				if (BasicStringUtil.isNullString(mark1)) {
					data.addAll(temp1.get(mark1));
				} else {
					Map<String, Object> temp2 = new LinkedHashMap<String, Object>();
					temp2.put("ID", "DIR" + Math.random() * System.currentTimeMillis());
					temp2.put("NAME", mark1);
					temp2.put("children", temp1.get(mark1));
					data.add(temp2);
				}
			}
			System.out.println("data"+data);

//			if (BasicStringUtil.isNotNullString(ajCode)) {
//				res.put("data2", DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT JNXX_NO, JNXX_TITLE,JNXX_PAGES FROM  WHERE AJ_CODE = '"+ajCode+"'"));
//			}

			if (BasicStringUtil.isNotNullString(ajCode)) {

				HttpSession session = request.getSession();

				RSMemoryMgr rsMgr =  RSMemoryMgr.getRSMemoryMgrfromSession(session,"DOC_MODEL_JNXX");
				rsMgr.findRow(BasicStringUtil.getParseMapString("AJ_CODE="+ajCode));

				res.put("data2", rsMgr.getBatchQueryResultList());


				//res.put("data2", DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT JNXX_NO, JNXX_TITLE,JNXX_PAGES FROM  WHERE AJ_CODE = '"+ajCode+"'"));
			}

			res.put("data", data);
			res.put("excuteAction", true);
		} else {
			res.put("message", "获取ajType为空！");
			res.put("excuteAction", false);
		}

		return JSONObject.fromObject(res).toString();
	}

	/**
	 * 创建 DOC_MODEL_XXX memory，方便之后使用
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/createRsMemory", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String createRsMemory (HttpServletRequest request) throws IOException
	{
	    HttpSession session = request.getSession();

	    String docId = request.getParameter("ID");
	    String rsmemoryname = request.getParameter("rsmemoryname");
	    String action = request.getParameter("action");

	    String userAddOtherName = request.getParameter("userAddOtherName");
	    String defKey = null;
	    String defValue = null;

	    synchronized (session)
	    {
	      if (!RSMemoryMgrOperatorFunction.isExistRSMemoryMgrfromSession(session, rsmemoryname))
	      {
	        RSMemoryCreateMap.removeUserLoginSessionParamValueMap(session, rsmemoryname);

	        TreeMap<String, Object> defMap = new TreeMap<String, Object>();

	        if (BasicStringUtil.isNotNullString(userAddOtherName))
	        {
	          String[] array = userAddOtherName.split(",");
	          if (array != null && array.length > 0)
	          {
	            for (int i = 0; i < array.length; i++)
	            {
	              defKey = array[i];
	              defValue = request.getParameter(defKey);

	              if (defKey != null) {
	                defMap.put(defKey, defValue);
	              }
	            }
	          }
	        }
	        RSMemoryCreateMap.putUserLoginSessionParamValueMap(session, "DOC_MODEL", defMap);
	      }
	    }

	    session.setAttribute("docGetDefineRSMemoryAction", action);

	    Map<String, Object> res = new HashMap<String, Object>();
	    res.put("excuteAction", false);


	    if ((new docGetDefineRSMemory(false)).createRsmemoryByDocID(session, docId))
	    {
			res.put("excuteAction", true);
			res.put("message", "文档模型创建成功！");
	    }

		return JSONObject.fromObject(res).toString();
	}

	/**
	 *
	 * @param request
	 * @return
	 * @throws
	 */

	@RequestMapping(value="/getDocInfo", produces="application/json;charset=UTF-8")
	@ResponseBody
	public Map<String, Object> getDocInfo (HttpServletRequest request)
	{
	    String ajCode = request.getParameter("ajCode");
	    String dirName = request.getParameter("dirName");
	    Map<String, Object> result = AjGatherService.getDocInfo(ajCode, dirName);
		return result;
	}

	/**
	 *
	 * @param request
	 * @return
	 * @throws
	 */

	@RequestMapping(value="/getJnxxs", produces="application/json;charset=UTF-8")
	@ResponseBody
	public Map<String, Object> getJnxxs (HttpServletRequest request)
	{
		String ajCode = request.getParameter("ajCode");
		Map<String, Object> result = AjGatherService.getJnxxs(ajCode);
		return result;
	}

	/**
	 *
	 * @param request
	 * @return
	 * @throws
	 */

	@RequestMapping(value="/getFilesByJnxxNo", produces="application/json;charset=UTF-8")
	@ResponseBody
	public Map<String, Object> getFilesByJnxxNo (HttpServletRequest request)
	{
		String ajCode = request.getParameter("ajCode");
		String jnxxNo = request.getParameter("jnxxNo");
		Map<String, Object> result = AjGatherService.getFilesByJnxxNo(ajCode, jnxxNo);
		return result;
	}

}
