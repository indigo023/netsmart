package netsmart.recordOperations;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping(value="/netsmart/recordOperations/RecordOperationScanQuery")
public class RecordOperationScanQuery
{
	public static final Logger log = Logger.getLogger(RecordOperationScanQuery.class.getName());
	
	@SuppressWarnings("rawtypes")
	@RequestMapping(value="/recordScan", produces="text/html;charset=UTF-8")
	@ResponseBody
	public String recordScan (HttpServletRequest request)
	{
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(RecordOperationScanQuery.class.getName());
		
		String userCode = request.getParameter("userCode");
		String ajCode = request.getParameter("ajCode");
		String ajName = request.getParameter("ajName");
		String doFlag = request.getParameter("doFlag");
		//先判断档案有没有
		String selsql = "select aj_code from loan_main_mark_log where aj_code = '"+ajCode+"'";
		boolean flag = false;
		if(BasicStringUtil.isNullString(dbTran.getFirstSQLFieldValue(selsql)))
		{
			log.info("查询发现日志中无创建记录，需先更新创建记录！");
			//如果不存在记录，则先插入一条创建记录
			String createsql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME)"
					+ "select aj_code,aj_scanman,aj_name,'0',create_time from loan_main_ajxx where aj_code = '"+ajCode+"'";
			if(dbTran.ExecuteUpdateOnlyoneSQL(createsql))
			{
				flag = true;
				log.info("操作日志插入创建信息成功！");
			}
			else
			{
				flag = false;
				log.info("操作日志插入创建信息失败！");
			}
		}
		else
		{
			flag = true;
		}
		if(flag)
		{
			flag = false;
			String inssql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) "
					+ "values('"+ajCode+"','"+userCode+"','"+ajName+"',"+doFlag+",NOW())";
			if(dbTran.ExecuteUpdateOnlyoneSQL(inssql))
			{
				flag = true;
				log.info("操作日志插入扫描查看信息成功!");
			}
			
		}
		
		return String.valueOf(flag);
	}
	
	
	

}
