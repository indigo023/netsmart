package rsmemory.json.miniui;

import rsmemory.RSMemoryMgr;

import javax.servlet.http.HttpServletRequest;

public class GetReadyData implements AjaxJsonInterface 
{
	public boolean ajaxExecute(AjaxJsonActionItem ajax, HttpServletRequest request, RSMemoryMgr rsMgr) 
	{

		String method = request.getParameter("method");

		if ("showHideRsFields".equals(method))
		{
			ajax.setAjaxReturnMap(MiniBindEbsUtil.getColumnsConfig(request));
		}
		else if ("showHideQueryRsFields".equals(method))
		{
			ajax.setAjaxReturnMap(MiniBindEbsUtil.getQueryColumnsConfig(request));
		}
		else if ("showCombinedQuery".equals(method))
		{
			// 获取组合查询数据
			ajax.setAjaxReturnMap(MiniBindEbsUtil.showCombinedQuery(request));
		}
		else if ("getGridColumnsData".equals(method))
		{
			// 获取表格列组装数据
			ajax.setAjaxReturnList(MiniBindEbsUtil.getGridColumnsData(request));
		}

		return true;
	}

	
}