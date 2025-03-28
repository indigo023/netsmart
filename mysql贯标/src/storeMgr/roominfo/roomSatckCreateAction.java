package storeMgr.roominfo;

import basic.BasicNumberUtil;
import basic.BasicUtil;
import database.DBExecuteMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.RSMemoryMgr;
import rsmemory.RSMemoryMgrOperatorFunction;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.TreeMap;

public class roomSatckCreateAction
  extends Action
{
  static final Logger _$1 = Logger.getLogger("storeMgr.roominfo.roomSatckCreateAction");
  
  private boolean _$1(String paramString)
  {
    return DBExecuteMgr.ExecuteUpdateSQL("UPDATE BASIC_ROOM_INFO SET ROOM_FLAG=1 WHERE ID =" + paramString) == 1;
  }
  
  private int _$2(String paramString)
  {
    return DBExecuteMgr.getRowCount("SELECT PARENT_ID FROM BASIC_ROOM_INFO WHERE PARENT_ID =" + paramString);
  }
  
  private String getItemOrder(String paramString)
  {
    return DBExecuteMgr.getFirstSQLFieldValue("SELECT CONCAT(MAX(ITEM_ORDER),0) AS MAX_ITEM_ORDER FROM BASIC_ROOM_INFO WHERE PARENT_ID=" + paramString);
  }
  
  public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse)
    throws Exception
  {
    HttpSession localHttpSession = paramHttpServletRequest.getSession();
    paramHttpServletRequest.setCharacterEncoding("GBK");
    if (!RSMemoryMgrOperatorFunction.isVaildUserLogin(localHttpSession)) {
      return paramActionMapping.findForward("CheckLoginAction");
    }
    String str1 = null;
    String str2 = paramHttpServletRequest.getParameter("ROOM_ID");
    
    int i = 0;
    int itemOrder = 0;
    
    String str3 = paramHttpServletRequest.getParameter("STACKNUMBER");
    String str4 = paramHttpServletRequest.getParameter("STACK_ROW");
    String str5 = paramHttpServletRequest.getParameter("STACK_COL");
    String str6 = paramHttpServletRequest.getParameter("STACK_BOX");
    String stackLength = paramHttpServletRequest.getParameter("STACK_LENGTH");
    String str7 = paramHttpServletRequest.getParameter("DOC_TYPE");
    String str8 = paramHttpServletRequest.getParameter("STACK_BACK");
    TreeMap localTreeMap = null;
    
    int j = 0;
    
    paramHttpServletRequest.setAttribute("rsmemoryname", "basicbranchroomstackcnftreeitemcnf");
    if (!RequestDefine.isOnlyFormSubmit(paramHttpServletRequest))
    {
      paramHttpServletRequest.setAttribute("RequestErrorMessage", "表单数据被重复提交！");
      return paramActionMapping.findForward("failure");
    }
    if (!BasicUtil.isNumberString(str3))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【档案架数量】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (!BasicUtil.isNumberString(str4))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【档案架行数】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (!BasicUtil.isNumberString(str5))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【档案架列数】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (!BasicUtil.isNumberString(str6))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【档案架盒容量】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (BasicUtil.isNullString(str7))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【文档类型】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (BasicUtil.isNullString(str8))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的【是否双面】不合法!");
      return paramActionMapping.findForward("success");
    }
    if (BasicUtil.isNullString(str2))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你提交的待创建档案室代码为空！");
      return paramActionMapping.findForward("success");
    }
    RSMemoryMgr localRSMemoryMgr = null;
    if ((localRSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, "basicbranchroomstackcnftreeitemcnf")) == null)
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
      return paramActionMapping.findForward("failure");
    }
    if (BasicUtil.isNullString(str1 = localRSMemoryMgr.getRsmemoryOtherValue("USER_BRANCH_CODE")))
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户登录信息中并不存在机构网点代码设置！");
      return paramActionMapping.findForward("success");
    }
    i = _$2(str2);
    if ((j = BasicUtil.getNumber(str3)) > 0)
    {
      itemOrder = BasicNumberUtil.getNumber(getItemOrder(str2));
      System.out.println("itemOrder" + itemOrder);
      for (int k = 1; k <= j; k++)
      {
        (localTreeMap = new TreeMap()).put("NAME", BasicUtil.fillLeftString(String.valueOf(k + i), 2, "0") + "号档案架");
        
        localTreeMap.put("PARENT_ID", str2);
        localTreeMap.put("STACK_ROW", str4);
        localTreeMap.put("STACK_COL", str5);
        localTreeMap.put("STACK_BOX", str6);
        localTreeMap.put("STACK_LENGTH", stackLength);
        localTreeMap.put("DOC_TYPE", str7);
        localTreeMap.put("STACK_BACK", str8);
        localTreeMap.put("TYPE", "01");
        localTreeMap.put("BRANCH_CODE", str1);
        localTreeMap.put("ITEM_ORDER", String.valueOf(itemOrder++));
        if (!localRSMemoryMgr.addRow(localTreeMap))
        {
          RequestDefine.setRequestErrMsg(paramHttpServletRequest, "档案室档案架创建失败!" + localRSMemoryMgr.getMessage());
          return paramActionMapping.findForward("success");
        }
      }
      _$1(str2);
    }
    else
    {
      RequestDefine.setRequestErrMsg(paramHttpServletRequest, "档案室【档案架数量】小于1");
      return paramActionMapping.findForward("success");
    }
    paramHttpServletRequest.setAttribute("RequestRelationTreeControl", "basicbranchroomcnf");
    paramHttpServletRequest.setAttribute("RequestRelationTreeControlID", str2);

    RequestDefine.setRequestShowMsg(paramHttpServletRequest, "档案室档案架创建成功！");
    return paramActionMapping.findForward("success");
  }
}
