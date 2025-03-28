package storeMgr.doccreate;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

import java.util.Map;

public class AppendTransFileOther {
    static final Logger logger = Logger.getLogger("storeMgr.doccreate.AppendTransFile");

    private static boolean createJnxx(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue(
                "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map<String, String> tmpMap = dbTran.getSelectSQLFieldMap(
                    "select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='" +
                            ajCode + "'");
            String item_order = dbTran
                    .getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");
            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);
            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
                retFlag = true;
            } else {
                System.out.println("插入目录数据成功");
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    public boolean appendFileOper(String ajCode, String shareAjCode, String sfz, String ajDate, String transCode) {
        System.out.println("进入appendFileOper");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        if (initTransJnxx(dbTran, ajCode, ajDate, sfz, shareAjCode, transCode)) {
            System.out.println("处理成功");
            return true;
        }
        System.out.println("处理失败");
        return false;
    }

    private boolean initTransJnxx(DBExecuteTranMgr dbTran, String ajCode, String ajDate, String field04, String shareAjCode, String transCode) {
        boolean bRet = false;
        String message = "";
        String selSql = "";
        if ("ALL".equals(transCode)) {
            selSql = "SELECT DISTINCT(JNXX_NO),JNXX_TITLE from TRANS_CONFIG";
        } else {
            selSql = "SELECT DISTINCT(JNXX_NO),JNXX_TITLE from TRANS_CONFIG WHERE PDF_TYPE like '%" + transCode + "%'";
        }
        Map configMap = dbTran.ExecuteSelectAllSQL(selSql);
        Map configMapCell = null;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (BasicStringUtil.isNullString(shareAjCode)) {
            String shareSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD04 = '" + field04 + "' AND AJ_DATE = '" + ajDate + "' AND FIELD03 = 'TRANS_BUS'";
            shareAjCode = dbTran.getFirstSQLFieldValue(shareSql);
        }
        if (connectServer)
            for (int i = 1; i < configMap.size(); i++) {
                bRet = false;
                configMapCell = (Map) configMap.get(String.valueOf(i));
                if (createJnxx(ajCode, (String) configMapCell.get("JNXX_NO"), dbTran, (String) configMapCell.get("JNXX_TITLE"))) {
                    String existSql = "SELECT AJ_CODE FROM  WHERE JNXX_NO = '" + configMapCell.get("JNXX_NO") + "' AND AJ_CODE = '" + ajCode + "'";
                    if (dbTran.isExistsData(existSql)) {
                        String shareExistSql = "SELECT * FROM  WHERE FILE_NUM > 0 AND JNXX_NO = '" + configMapCell.get("JNXX_NO") + "' AND AJ_CODE = '" + shareAjCode + "'";
                        if (dbTran.isExistsData(shareExistSql)) {
                            if (deleteExistFile(dbTran, ajCode, (String) configMapCell.get("JNXX_NO"), field04)) {
                                System.out.println("删除旧共享文件成功");
                                System.out.println("shareAjCode:" + shareAjCode);
                                System.out.println("JNXX_NO:" + configMapCell.get("JNXX_NO"));
                                System.out.println("ajCode:" + ajCode);
                                if (copyDocumentWithJnxxNo(dbTran, client, shareAjCode, (String) configMapCell.get("JNXX_NO"), ajCode, (String) configMapCell.get("JNXX_NO"), field04)) {
                                    bRet = true;
                                } else {
                                    message = "复制个人库文件失败";
                                    break;
                                }
                            }
                        } else {
                            message = "无共享文件，跳过" + configMapCell.get("JNXX_NO");
                            bRet = true;
                        }
                    } else {
                        message = "待处理目录不存在，跳过" + configMapCell.get("JNXX_NO");
                    }
                } else {
                    message = "创建大数据目录失败";
                    break;
                }
            }
        System.out.println(message);
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    private boolean copyDocumentWithJnxxNo(DBExecuteTranMgr dbTran, docClient client, String shareAjCode, String shareJnxxNo, String ajCode, String ajxxNo, String field04) {
        String rootPath = AppendTransFileOther.class.getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        String tempPath = BasicFileUtil.getMakeFilePath(rootPath, "temp");
        String message = "";
        boolean bRet = false;
        if (client.setLocalDirectory(tempPath)) {
            int fileCount = dbTran.getRowCount("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + shareAjCode + "' AND JNXX_NO = '" + shareJnxxNo + "'");
            if (fileCount == 0) {
                bRet = true;
                message = "共享档案中该目录无文件，业务档案无需共享";
            } else {
                for (int i = 0; i < fileCount; i++) {
                    bRet = false;
                    if (client.openDocument(shareAjCode, shareJnxxNo, 1)) {
                        String tmpFileName = client.loadFile(Integer.valueOf(i + 1).intValue());
                        if (BasicFileUtil.isExistFile(BasicFileUtil.getMakeFilePath(tempPath, tmpFileName))) {
                            if (client.openDocument(ajCode, ajxxNo, 1)) {
                                client.setFileDesc(field04);
                                if (client.appendFile(tmpFileName)) {
                                    bRet = true;
                                    message = "添加业务案卷文件成功";
                                } else {
                                    message = "添加新建案卷文件失败" + client.getMessage();
                                    break;
                                }
                            } else {
                                message = "打开业务案卷目录失败" + client.getMessage();
                                break;
                            }
                        } else {
                            message = "共享档案图片下载后不存在" + client.getMessage();
                            break;
                        }
                    } else {
                        message = "打开共享案卷目录失败" + client.getMessage();
                        break;
                    }
                }
            }
        } else {
            message = "设置工作路径失败";
        }
        System.out.println(message);
        return bRet;
    }

    private boolean deleteExistFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String sfz) {
        boolean bRet = false;
        String rootPath = AppendTransFileOther.class.getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        String tempPath = BasicFileUtil.getMakeFilePath(rootPath, "temp");
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(tempPath);
            boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
            if (openDocument) {
                int pageCount = dbTran.getRowCount("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_DESC = '" + sfz + "'");
                if (pageCount > 0) {
                    for (int i = 0; i < pageCount; i++) {
                        bRet = false;
                        String pageNo = dbTran.getFirstSQLFieldValue("SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_DESC = '" + sfz + "'");
                        if (BasicStringUtil.isNotNullString(pageNo))
                            if (client.deleteFile(Integer.valueOf(pageNo).intValue())) {
                                bRet = true;
                            } else {
                                break;
                            }
                    }
                } else {
                    bRet = true;
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return bRet;
    }
}
