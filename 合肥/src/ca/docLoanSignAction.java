package ca;

import UserMgr.LoginUtil;
import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import storeMgr.util.GetBusiUtil;
import storeMgr.util.GetValueFromMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Map;

public class docLoanSignAction extends Action
{
    static final Logger _$1 = Logger.getLogger("ca.docLoanSignAction");
    public static final String imageFileName = "image";
    public static final String pdfFileName = "pdf";
    public static final String imageJnxxNo = "150001";
    public static final String pdfJnxxNo = "150002";
    public static final String singleuse = "onlyone";

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse)
            throws Exception
    {
        boolean bRet = false;

        Map signPerMap = null;
        String tmpAjCode = "";
        String jnxxNo = "";

        Map localObject1 = null;

        synchronized ("onlyone")
        {
            HttpSession localHttpSession = paramHttpServletRequest.getSession();

            int i = 0;
            String str1 = paramHttpServletRequest.getQueryString();
            System.out.println("docAjxxJnxxCreateAction.getQueryString():" + str1);

            str1 = BasicEndecrypt.getURLDecoderdecode(str1, "UTF-8");

            System.out.println("docAjxxJnxxCreateAction.getURLDecoderdecodeUTF-8:" + str1);

            localObject1 = BasicStringUtil.getParseMapString(str1, "&");

            if (localObject1 != null)
            {
                String userCode = GetValueFromMap.getValueByUpperKey(localObject1, "user");
                String busiCode = GetValueFromMap.getValueByUpperKey(localObject1, "business_code");
                String flowCode = GetValueFromMap.getValueByUpperKey(localObject1, "flow_code");
                String field01 = GetValueFromMap.getValueByUpperKey(localObject1, "field01");
                String ajBranch = GetValueFromMap.getValueByUpperKey(localObject1, "aj_branch");

                jnxxNo = GetValueFromMap.getValueByUpperKey(localObject1, "jnxxNo");

                System.out.println("jnxxNo具体的值:" + jnxxNo);
                LoginUtil localLoginUtil;
                if ((localLoginUtil = new LoginUtil()).AutoLogin(paramHttpServletRequest, userCode, true))
                {
                    System.out.println("2:");

                    localObject1.put("BUSINESS_CODE", busiCode);
                    localObject1.put("FIELD01", field01);
                    localObject1.put("AJ_BRANCH", ajBranch);


                    DBExecuteTranMgr dbTran = new DBExecuteTranMgr("ca.docLoanSignAction");

                    String classPath = docLoanSignAction.class.getClassLoader().getResource("/").getPath();

                    classPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));

                    System.out.println("classPath:" + classPath);
                    if (getAjCodeByBusiCode(dbTran, localObject1))
                    {
                        tmpAjCode = (String)localObject1.get("AJ_CODE");
                        System.out.println("tmpAjCode:" + tmpAjCode);

                        String getPersonSql = "SELECT UUID,ID_CARD,SIGN_NAME FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + tmpAjCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=0 ORDER BY RELATION_NAME ASC";

                        System.out.println("getPersonSql:" + getPersonSql);

                        if (dbTran.isExistsData(getPersonSql))
                        {
                            bRet = true;
                        }
                    }
                }
            }
        }

        System.out.println("bRet:" + bRet);
        if (bRet)
        {
            System.out.println("tmpAjCode-2:" + tmpAjCode);
            paramHttpServletRequest.setAttribute("ajCode", tmpAjCode);
            paramHttpServletRequest.setAttribute("jnxxNo", jnxxNo);

            return paramActionMapping.findForward("success");
        }

        paramHttpServletRequest.setAttribute("ajcode", (String)localObject1.get("AJ_CODE"));
        paramHttpServletRequest.setAttribute("ajname", (String)localObject1.get("AJ_NAME"));
        paramHttpServletRequest.setAttribute("ajtype", (String)localObject1.get("AJ_TYPE"));

        paramHttpServletRequest.setAttribute("jnxxNo", (String)localObject1.get("jnxxNo"));

        return paramActionMapping.findForward("success");
    }

    public static boolean getAjCodeByBusiCode(DBExecuteTranInterface dbTran, Map paraMap)
    {
        boolean bRet = false;

        if (GetBusiUtil.getAjTypeByBusiness(dbTran, paraMap))
        {
            String selSql = "SELECT AJ_CODE,AJ_NAME,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='{:AJ_TYPE}'  AND FIELD01='{:FIELD01}' AND AJ_BRANCH='{:AJ_BRANCH}' ";
            System.out.println("selSql:" + BasicParamString.getParseString(selSql, paraMap));
            Map ajCodeMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selSql, paraMap));
            System.out.println(ajCodeMap.size());
            System.out.println(ajCodeMap.toString());
            if (ajCodeMap.size() == 2)
            {
                Map ajCodeTmpMap = (Map)ajCodeMap.get("1");
                System.out.println(ajCodeTmpMap.toString());
                String ajCode = (String)ajCodeTmpMap.get("AJ_CODE");
                String ajName = (String)ajCodeTmpMap.get("AJ_NAME");
                String ajType = (String)ajCodeTmpMap.get("AJ_TYPE");

                if (BasicStringUtil.isNotNullString(ajCode))
                {
                    paraMap.put("AJ_CODE", ajCode);
                    paraMap.put("AJ_NAME", ajName);
                    paraMap.put("AJ_TYPE", ajType);

                    bRet = true;
                }
            }
        }
        return bRet;
    }
}