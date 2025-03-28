package ca;

import UserMgr.LoginUtil;
import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import storeMgr.util.GetBusiUtil;
import storeMgr.util.GetValueFromMap;

public class docLoanSignAction extends Action {
    static final Logger _$1 = Logger.getLogger("ca.docLoanSignAction");

    public static final String imageFileName = "image";

    public static final String pdfFileName = "pdf";

    public static final String imageJnxxNo = "150001";

    public static final String pdfJnxxNo = "150002";

    public static final String singleuse = "onlyone";

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        boolean bRet = false;
        Map signPerMap = null;
        String tmpAjCode = "";
        String jnxxNo = "";
        Map<String, String> localObject1 = null;
        synchronized ("onlyone") {
            HttpSession localHttpSession = paramHttpServletRequest.getSession();
            int i = 0;
            String str1 = paramHttpServletRequest.getQueryString();
            System.out.println("docAjxxJnxxCreateAction.getQueryString():" + str1);
            str1 = BasicEndecrypt.getURLDecoderdecode(str1, "UTF-8");
            System.out.println("docAjxxJnxxCreateAction.getURLDecoderdecodeUTF-8:" + str1);
            localObject1 = BasicStringUtil.getParseMapString(str1, "&");
            if (localObject1 != null) {
                System.out.println("localObject1 = " + localObject1);
                Map<String, String> upperCaseMap = new HashMap<String, String>();
                for (Map.Entry<String, String> entry : localObject1.entrySet()) {
                    String upperCaseKey = entry.getKey().toUpperCase();
                    upperCaseMap.put(upperCaseKey, entry.getValue());
                }
                System.out.println("upperCaseMap = " + upperCaseMap);
                String userCode = GetValueFromMap.getValueByUpperKey(upperCaseMap, "user");
                String busiCode = GetValueFromMap.getValueByUpperKey(upperCaseMap, "business_code");
                String flowCode = GetValueFromMap.getValueByUpperKey(upperCaseMap, "flow_code");
                String field01 = GetValueFromMap.getValueByUpperKey(upperCaseMap, "field01");
                jnxxNo = GetValueFromMap.getValueByUpperKey(upperCaseMap, "jnxxNo");
                System.out.println("jnxxNo具体的值:" + jnxxNo);
                LoginUtil localLoginUtil;
                if ((localLoginUtil = new LoginUtil()).AutoLogin(paramHttpServletRequest, userCode, true)) {
                    System.out.println("2:");
                    localObject1.put("BUSINESS_CODE", busiCode);
                    localObject1.put("FIELD01", field01);
                    DBExecuteTranMgr dbTran = new DBExecuteTranMgr("ca.docLoanSignAction");
                    String classPath = docLoanSignAction.class.getClassLoader().getResource("/").getPath();
                    classPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));
                    System.out.println("classPath:" + classPath);
                    if (getAjCodeByBusiCode((DBExecuteTranInterface)dbTran, localObject1)) {
                        tmpAjCode = localObject1.get("AJ_CODE");
                        System.out.println("tmpAjCode:" + tmpAjCode);
                        String getPersonSql = "SELECT UUID,ID_CARD,SIGN_NAME FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + tmpAjCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=0 ORDER BY RELATION_NAME ASC";
                        System.out.println("getPersonSql:" + getPersonSql);
                        if (dbTran.isExistsData(getPersonSql))
                            bRet = true;
                    }
                }
            }
        }
        System.out.println("bRet:" + bRet);
        if (bRet) {
            System.out.println("tmpAjCode-2:" + tmpAjCode);
            paramHttpServletRequest.setAttribute("ajCode", tmpAjCode);
            paramHttpServletRequest.setAttribute("jnxxNo", jnxxNo);
            return paramActionMapping.findForward("success");
        }
        paramHttpServletRequest.setAttribute("ajcode", localObject1.get("AJ_CODE"));
        paramHttpServletRequest.setAttribute("ajname", localObject1.get("AJ_NAME"));
        paramHttpServletRequest.setAttribute("ajtype", localObject1.get("AJ_TYPE"));
        paramHttpServletRequest.setAttribute("jnxxNo", localObject1.get("jnxxNo"));
        return paramActionMapping.findForward("success");
    }

    public static boolean getAjCodeByBusiCode(DBExecuteTranInterface dbTran, Map<String, String> paraMap) {
        boolean bRet = false;
        if (GetBusiUtil.getAjTypeByBusiness(dbTran, paraMap)) {
            String selSql = "SELECT AJ_CODE,AJ_NAME,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='{:AJ_TYPE}'  AND FIELD01='{:FIELD01}'  ";
            System.out.println("selSql:" + BasicParamString.getParseString(selSql, paraMap));
            Map ajCodeMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selSql, paraMap));
            System.out.println(ajCodeMap.size());
            System.out.println(ajCodeMap.toString());
            if (ajCodeMap.size() == 2) {
                Map ajCodeTmpMap = (Map)ajCodeMap.get("1");
                System.out.println(ajCodeTmpMap.toString());
                String ajCode = (String)ajCodeTmpMap.get("AJ_CODE");
                String ajName = (String)ajCodeTmpMap.get("AJ_NAME");
                String ajType = (String)ajCodeTmpMap.get("AJ_TYPE");
                if (BasicStringUtil.isNotNullString(ajCode)) {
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
