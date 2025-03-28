package netsmart.caijipage;

import netsmart.caijipage.service.CaijiPageService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping(value = "/netsmart/caiji/CaijiPageController")
public class CaijiPageController
{
	private Logger logger = Logger.getLogger(CaijiPageController.class.getName());
	
	@RequestMapping(value = "/getAjxxData", produces = "application/json;charset=UTF-8")
	@ResponseBody
	public String getAjxxData(HttpServletRequest request)
	{
//		Map retMap = new HashMap();
//		HttpSession session = request.getSession();
//		String userCode = (String) session.getAttribute(SessionDefine.UserCode);

		String ajCode = request.getParameter("AJ_CODE");
		CaijiPageService cps = new CaijiPageService();
		String retStr = cps.getAjxxRsFieldData(ajCode,request);
		return retStr;
	}
	
}
