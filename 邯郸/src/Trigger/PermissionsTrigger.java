//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package Trigger;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class PermissionsTrigger implements CustomFileTriggerInterface {
    private static Logger logger = Logger.getLogger(PermissionsTrigger.class.getName());

    public PermissionsTrigger() {
    }

    public boolean fileTriggerExecute(FileTriggerField fileTrriger) {
        boolean bRet = false;
        logger.info("ShareFileTriggerOperator fileOperType:" + fileTrriger.fileOperType);
        logger.info("ShareFileTriggerOperator cmdString:" + fileTrriger.env.cmdString);
        logger.info("ShareFileTriggerOperator fileoperTime:" + fileTrriger.fileoperTime);
        logger.info("ShareFileTriggerOperator pageNo:" + fileTrriger.env.pageNo);
        logger.info("ShareFileTriggerOperator docId:" + fileTrriger.env.docId);
        logger.info("ShareFileTriggerOperator flowId:" + fileTrriger.env.flowId);
        logger.info("ShareFileTriggerOperator docId:" + fileTrriger.env.docId);
        logger.info("ShareFileTriggerOperator userCode:" + fileTrriger.env.userCode);
        logger.info(fileTrriger.env);
        String ajCode = fileTrriger.env.docId;
        String user = fileTrriger.env.userCode;
        if (getFlag(fileTrriger.dbExecTran, ajCode)) {
            if (BasicStringUtil.isNotNullString(user)) {
                user=fileTrriger.dbExecTran.getFirstSQLFieldValue(" select OPER_MAN from DOC_DESTORY_WKBL where id in (SELECT DESTORY_id FROM DOC_DESTORY_DESC WHERE AJ_CODE ='"+ajCode+"') order by OPER_TIME desc");
                String ajTypeSql = fileTrriger.dbExecTran.getFirstSQLFieldValue("SELECT FIELD03 FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '"+ajCode+"' ");
                System.out.println("ajTypeSql"+ajTypeSql);
                if("DZDA_JCZM".equals(ajTypeSql)){
                    return true;
                }
                if (getGroupID(fileTrriger.dbExecTran, user)) {
                    bRet = true;
                    logger.info("执行删除权限");
                } else {
                    bRet = false;
                    logger.info("该用户未配置岗位权限!");
                    System.out.println("该用户未配置岗位权限!");
                }
            } else {
                logger.info("未获取到用户!");
                System.out.println("未获取到用户!");
            }
        } else {
            bRet = true;
            logger.info("执行删除流程");
        }

        System.out.println("flag = " + bRet);
        fileTrriger.actionMessage("权限不足，扫描文件不能删除");
        return bRet;
    }

    public static boolean getGroupID(DBExecuteTranMgr dbExecTran, String user) {
        boolean flag = false;
        String groupCode = systemConfigMgr.getConfigString("groupCode");
        System.out.println("*********************");
        logger.info("岗位删除权限id：" + groupCode);
        String selectSql = "SELECT GROUP_ID FROM GROUPS_USERS WHERE USER_ID= (SELECT ID FROM USERS WHERE NAME ='" + user + "')";
        logger.info("selectSql   ：" + selectSql);
        Map groupIDMap = dbExecTran.ExecuteSelectAllSQL(selectSql);
        Map tempMap = null;

        for(int i = 1; i < groupIDMap.size(); ++i) {
            tempMap = (Map)groupIDMap.get(String.valueOf(i));
            String groupID = (String)tempMap.get("GROUP_ID");
            System.out.println("groupID:" + groupID);
            if (groupCode.equals(groupID)) {
                flag = true;
                break;
            }
        }

        logger.info("GroupIDMap:" + groupIDMap);
        return flag;
    }

    public static boolean getFlag(DBExecuteTranMgr dbtran, String ajcode) {
        boolean flag = true;
        String selectSqll = "SELECT FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajcode + "'";
        String flagNumSql = dbtran.getFirstSQLFieldValue(selectSqll);
        System.out.println("flagNumSql:" + flagNumSql);

        try {
            Integer flagNum = Integer.valueOf(flagNumSql);
            if (flagNum >= 5) {
                flag = true;
            } else {
                flag = false;
            }
        } catch (NumberFormatException var6) {
            var6.printStackTrace();
        }

        return flag;
    }
}
