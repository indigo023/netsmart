package storeMgr.destoryinfo;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClientMgr;
import storeMgr.docindex.jnxxdir.ShareFileManager;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class destoryAjxxUtil {
    private String _$1 = "删除(销毁)案卷信息操作成功!";

    public void actionMessage(String paramString) {
        this._$1 = paramString;
    }

    public boolean destoryAjxxCode(String paramString1, String paramString2, boolean paramBoolean) {
        int i = 0;
        int j = 1;
        String str1 = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        Map localMap1 = null;
        Map localMap2 = null;
        Map localMap3 = null;
        Map localMap4 = null;
        actionMessage("删除(销毁)案卷信息操作成功!");
        DBExecuteTranMgr localDBExecuteTranMgr;
        if ((localDBExecuteTranMgr = new DBExecuteTranMgr("storeMgr.destoryinfo.destoryAjxxCode")).beginTran("destoryAjxxCode")) {
            str1 = "SELECT AJ_TYPE,BOX_WKBL,BOX_DOC_POS,FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + paramString1 + "'";
            String docServerIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
            ShareFileManager mag = new ShareFileManager();
            docClientMgr docclient = new docClientMgr(docServerIp);
            if (localDBExecuteTranMgr.isExistsData(str1)) {
                if ((localMap1 = localDBExecuteTranMgr.getSelectSQLFieldMap(str1)) != null) {
                    str2 = (String)localMap1.get("BOX_WKBL");
                    str3 = (String)localMap1.get("BOX_DOC_POS");
                    str4 = (String)localMap1.get("FLAG");
                    str5 = (String)localMap1.get("AJ_TYPE");
                    if (BasicStringUtil.isNotNullString(str3, str4)) {
                        if (docclient != null) {
                            boolean bRet = docclient.ping();
                            System.out.println("bRet:" + bRet + "---" + docclient.getMessage());
                            docclient.operatorTriggerStop();
                            System.out.println("paramString1:" + paramString1);
                            str1 = "INSERT INTO LOAN_MAIN_DELETE(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,DELETE_MAN) ";
                            str1 = String.valueOf(str1) + " SELECT AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,'" + paramString2 + "' FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + paramString1 + "'";
                            localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                            if (docclient.deleteMultDocument(paramString1)) {
                                if ("30".equalsIgnoreCase(str4)) {
                                    if (BasicStringUtil.isNotNullString(str2)) {
                                        str2 = (String)localMap1.get("BOX_WKBL");
                                        str3 = (String)localMap1.get("BOX_DOC_POS");
                                        str1 = "UPDATE LOAN_MAIN_AJXX SET BOX_DOC_POS=BOX_DOC_POS-1 WHERE BOX_WKBL='" + str2 + "' and BOX_DOC_POS>" + str3;
                                        localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                                        str1 = "UPDATE DOC_BOX_WKBL SET DOC_COUNT=DOC_COUNT-1,BOX_FLAG=1 WHERE BOX_ID='" + str2 + "'";
                                        localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                                        str1 = "UPDATE DOC_BOX_WKBL SET DOC_COUNT=0,BOX_FLAG=0 WHERE BOX_ID='" + str2 + "' and DOC_COUNT<=0";
                                        localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                                    }
                                } else {
                                    actionMessage("待销毁删除的档案不是【装盒】状态!");
                                }
                            } else {
                                actionMessage("删除文件影像以及数据失败!");
                                j = 0;
                            }
                            docclient.operatorTriggerStart();
                            docclient.returnConnection();
                        } else {
                            actionMessage("连接文档服务器失败!");
                            j = 0;
                        }
                    } else {
                        actionMessage("获取档案【" + paramString1 + "】的信息失败!");
                        j = 0;
                    }
                } else {
                    actionMessage("查询档案【" + paramString1 + "】的信息失败!");
                    j = 0;
                }
            } else {
                actionMessage("档案【" + paramString1 + "】的信息不存在!");
                j = 0;
            }
            if (j != 0) {
                if ("014".equalsIgnoreCase(str5))
                    localDBExecuteTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_ZQMX WHERE AJ_CODE='" + paramString1 + "'");
                localDBExecuteTranMgr.commitTran();
            } else {
                localDBExecuteTranMgr.roolbackTran();
            }
        } else {
            j = 0;
        }
        return (j == 1);
    }

    public String getLastError() {
        return this._$1;
    }
}
