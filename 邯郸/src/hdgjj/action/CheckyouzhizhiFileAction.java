package hdgjj.action;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class CheckyouzhizhiFileAction implements AjaxJsonInterface{
	static final Logger logger = Logger.getLogger("hdgjj.action.CheckZuofeiFileAction");

	public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr)
	{
		logger.info("=================进入CheckZuofeiFileAction接口成功!!=========================");
		actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
		// 当前操作的案卷编号aj_code
		String ajCode = request.getParameter("AJ_CODE");
		String jnxxNo = request.getParameter("JNXX_NO");

		Map resultMap = new HashMap();
		if (BasicStringUtil.isNotNullString(ajCode, jnxxNo))
		{
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
			String sql="select page_no from loan_main_file where aj_code ='"+ajCode+"' and jnxx_no = "+jnxxNo;
			logger.info("sql---------------"+sql);
			if(dbTran.isExistsData(sql))
			{
				biaoji(request,dbTran, ajCode ,jnxxNo,resultMap );
			}
			else
			{
				resultMap.put("code", Integer.valueOf(0));
				resultMap.put("message", "未提交的资料，请使用控件左上角的删除按钮进行删除！");
			}
		} else
		{
			resultMap.put("code", Integer.valueOf(0));
			resultMap.put("message", "请选择有纸质的指定资料");
		}

		actionItem.setAjaxReturnMap(resultMap);
		return true;

	}
	
	
	private boolean biaoji(HttpServletRequest request,DBExecuteTranMgr dbTran, String ajCode ,String jnxxNo , Map resultMap )
	{
		// 当前柜员号
		String userCode = request.getParameter("USER_CODE");
		/*String fileDesc = dbTran.getFirstSQLFieldValue("select file_desc from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo);
		if (BasicStringUtil.isNullString(fileDesc))
		{
			fileDesc = "【有纸质】--图像";
		} else
		{
			if (fileDesc.startsWith("【有纸质】"))
			{
				fileDesc = fileDesc;
			} else
			{
				fileDesc = "【有纸质】--" + fileDesc;
			}
		}*/

		String updateSql = "update  set have_paper=1 where  aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo;
		if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
		{
			resultMap.put("code", Integer.valueOf(1));
			resultMap.put("message", "有纸质标记成功");
		} else
		{
			resultMap.put("code", Integer.valueOf(0));
			resultMap.put("message", "从控件上有纸质失败，失败sql:" + updateSql);
			logger.info("从控件上有纸质标记失败，失败sql:" + updateSql);
		}
		
		return true;
	}
}
