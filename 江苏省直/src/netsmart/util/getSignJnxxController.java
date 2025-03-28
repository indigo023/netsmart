package netsmart.util;

import database.DBExecuteMgr;
import net.sf.json.JSONArray;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/util"})
public class getSignJnxxController
{
  @RequestMapping(value={"/getJnxxData"}, produces={"text/json;charset=UTF-8"})
  @ResponseBody
  public String getJnxxData(HttpServletRequest request)
  {
    String businessCode = request.getParameter("BUSINESS_CODE");
    
    List<Map> list = new ArrayList();
    Map jnxxMap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT ID,NAME FROM LOAN_MAIN_AJXXNAME WHERE SIGN_FLAG=1 AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))");
    Map tmpMap = null;
    for (int i = 1; i < jnxxMap.size(); i++)
    {
      tmpMap = (Map)jnxxMap.get(String.valueOf(i));
      
      Map<String, String> dataMap = new HashMap();
      dataMap.put("id", (String)tmpMap.get("ID"));
      dataMap.put("text", (String)tmpMap.get("NAME"));
      
      list.add(dataMap);
    }
    return JSONArray.fromObject(list).toString();
  }
}
