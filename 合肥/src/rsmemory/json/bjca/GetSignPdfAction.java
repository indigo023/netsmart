package rsmemory.json.bjca;

import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class GetSignPdfAction
        implements AjaxJsonInterface
{
    public static final String imageFileName = "image";
    public static final String pdfFileName = "pdf";
    public static final String imageJnxxNo = "150001";
    public static final String pdfJnxxNo = "150002";
    public static final String tempFolder = "temp";

    private String getRootPath()
    {
        String classpath = GetSignPdfAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        System.out.println("GetSignPdfAction:");

        String uuidStr = arg1.getParameter("uuid");

        String randomStr = "";

        String strSql = "SELECT LINK_UUID,UUID,RAND_STR,AJ_CODE FROM COMBINE_MAKE_UUID WHERE LINK_UUID= '" + uuidStr + "' ";

        Map linkMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
        if (linkMap.size() > 0) {
            uuidStr = (String)linkMap.get("UUID");
            randomStr = (String)linkMap.get("RAND_STR");

            System.out.println("GetSignPdfListAction--uuidStr:" + uuidStr);
            System.out.println("GetSignPdfListAction--randomStr:" + randomStr);
            if (BasicStringUtil.isNullString(uuidStr)) {
                return false;
            }
            strSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,SIGN_NAME,JNXX_NO FROM COMBINE_PERSON_INFO WHERE UUID='" + uuidStr + "' ";

            Map uuidMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
            System.out.println("uuidMap:" + uuidMap.size());
            String tmpAjCode = (String)uuidMap.get("AJ_CODE");
            String signName = (String)uuidMap.get("SIGN_NAME");
            String idCard = (String)uuidMap.get("ID_CARD");
            String jnxxNo = (String)uuidMap.get("JNXX_NO");

            System.out.println("tmpAjCode:" + tmpAjCode);

            String newAjCode = DBExecuteMgr.getFirstSQLFieldValue("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='" + tmpAjCode + "' AND JNXX_NO=" + jnxxNo);

            Map signMap = new TreeMap();

            String selSql1 = "SELECT PDF_PATH,PDF_NAME,PDF_NEWNAME,JNXX_NO FROM COMBINE_PDF_INFO WHERE AJ_CODE='" + newAjCode + "' AND JNXX_NO=" + jnxxNo + " ORDER BY SIGN_FLAG DESC";

            Map pathMap = DBExecuteMgr.getSelectSQLFieldMap(selSql1);
            System.out.println("pathMap1:" + pathMap.size());
            if (pathMap.size() > 0) {
                String classPath = GetSignPdfListAction.class.getClassLoader().getResource("/").getPath();

                classPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));

                Map singleDownMap = new HashMap();
                if (downloadFileUtil.downloadSingleFile(singleDownMap, classPath, tmpAjCode, (String)pathMap.get("JNXX_NO"), (String)pathMap.get("PDF_NAME"))) {
                    System.out.println("downPath:" + (String)singleDownMap.get("DOWN_PATH"));

                    String newFileFolder = "temp/" + (String)singleDownMap.get("DOWN_PATH");

                    Map returnMap = new HashMap();
                    String root = getRootPath();
                    String filePath = root + "/temp/" + (String)singleDownMap.get("DOWN_PATH");
                    System.out.println(filePath);

                    String base64FromFile = BasicEndecrypt.getBASE64FromFile(filePath);
                    returnMap.put("pdf", base64FromFile);

                    arg0.setAjaxReturnMap(returnMap);
                }
            }
        }

        return true;
    }
}