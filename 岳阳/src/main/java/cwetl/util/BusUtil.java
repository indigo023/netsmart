package cwetl.util;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BusUtil {

    private static Logger logger = Logger.getLogger(BusUtil.class.getName());
    public static boolean MarkPerDay(String doDate, String cwMapStr)
    {
        boolean flag = false;
        cwMapStr = "";
        List fileTypeList = initMonthList(cwMapStr);
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String fileType = "";
        for (int i = 0; i < fileTypeList.size(); i++)
        {
            fileType = (String)fileTypeList.get(i);
            if (existInsertDayData(fileType, doDate, dbTran))
            {
                flag = true;
            }
            else {
                logger.info("记录大表单日期出错，file_type:" + fileType + ";do_Date:" + doDate);
            }
        }

        if (flag)
        {
            return true;
        }

        logger.info("一条数据都没有插入成功");
        return false;
    }

    public static List initMonthList(String cwMapStr)
    {
        List fileTypeList = new ArrayList();
        if (BasicStringUtil.isNullString(cwMapStr))
        {
            fileTypeList.add("JZPZ01");
        }
        else {
            String[] cwMapStrArr = cwMapStr.split(",");
            for (int i = 0; i < cwMapStrArr.length; i++)
            {
                fileTypeList.add(cwMapStrArr[i]);
            }
        }
        return fileTypeList;
    }


    public static boolean existInsertDayData(String fileType, String doDate, DBExecuteTranMgr dbTran)
    {
        if (BasicStringUtil.isNotNullString(fileType, doDate))
        {
            String existDate = dbTran.getFirstSQLFieldValue("select DO_DATE from BS_CW_DODATE where do_date='" + doDate + "' and file_type='" + fileType + "'");
            if (BasicStringUtil.isNullString(existDate))
            {
                String id = dbTran.getSequence("S_BS_CW_DODATE ");
                String insertSql = "INSERT INTO BS_CW_DODATE (ID,FILE_TYPE,DO_DATE,SYN_DATA_FLAG,SYN_PDF_FLAG) VALUES ('" + id + "','" + fileType + "','" + doDate + "','0','0') ";

                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
                {
                    return true;
                }

                logger.info("记录当天日期和表单类型数据失败，sql：" + insertSql);
                return false;
            }

            return true;
        }

        System.out.println("日期或者fileType为空");
        return false;
    }


    public static List initList(String cwMapStr)
    {
        List fileTypeList = new ArrayList();

        if (BasicStringUtil.isNullString(cwMapStr))
        {
            fileTypeList.add("JZPZ01");
//            fileTypeList.add("JZPZLS");
            /*fileTypeList.add("KMMX");
            fileTypeList.add("YETJB");*/
        }
        else
        {
            String[] cwMapStrArr = cwMapStr.split(",");
            for (int i = 0; i < cwMapStrArr.length; i++)
            {
                fileTypeList.add(cwMapStrArr[i]);
            }
        }
        return fileTypeList;
    }


    public static boolean existData(String fileType, String businessCode, DBExecuteTranMgr dbTran)
    {
        String ajType = dbTran.getFirstSQLFieldValue("select code from basic_doc_info where id =(select doc_id from  basic_doc_business where business_code ='" + businessCode + "')");
        String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '" + ajType + "' ");

        if (BasicStringUtil.isNull2String(ajType, jnxxNo))
        {
            System.out.println("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '" + ajType + "' ");
            return false;
        }

        System.out.println("4444");
        return true;
    }

    public static boolean isExistAjxxData(DBExecuteTranMgr dbTran, String field01, String ajType,String field02) {
        boolean isExist = false;

        String retStr = dbTran.getFirstSQLFieldValue("select t.aj_code from loan_main_ajxx t where t.field01='" + field01 + "' and t.aj_Type='" + ajType + "' and t.field02='"+field02+"'");

        if (BasicStringUtil.isNotNullString(retStr))
        {

            isExist = true;
        }
        return isExist;
    }

    public static Map getAjxxMap(DBExecuteTranMgr dbTran, String field01, String ajType) {
        String selectSql = "select AJ_CODE from loan_main_ajxx where field01='" + field01 + "' and aj_Type='" + ajType + "'";
        Map ajxxMaps = dbTran.ExecuteSelectAllSQL(selectSql);
        Map ajxxMap = null;
        if (ajxxMaps.size() > 1)
        {
            ajxxMap = (Map)ajxxMaps.get("1");
        }

        return ajxxMap;
    }

    public static boolean createJnxx(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran, String ajType) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx))
        {
            Map tmpMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='" + ajCode + "'");
            String item_order = dbTran.getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");
            String jnxxTitle = dbTran.getFirstSQLFieldValue("SELECT NAME FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '" + ajType + "' and id='"+jnxxNo+"'");
            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);

            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap)))
            {
                System.out.println("插入目录数据成功");
                retFlag = true;
            }
            else {
                System.out.println("插入目录数据成功");
            }
        }
        else {
            retFlag = true;
        }
        return retFlag;
    }

    public static String getRootPath() {
        String classpath = BusUtil.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeFilePath(rootPath, "pdf_temp");
    }

    public static boolean createPdfTempDir(String pdfTempDirPath) {
        if (BasicStringUtil.isNotNullString(pdfTempDirPath))
        {
            File pdfTempDir = new File(pdfTempDirPath);
            if (!pdfTempDir.exists())
            {
                if (!pdfTempDir.mkdirs())
                {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean appendSheetPdfFile(String ajCode, String jnxxNo, String fileName, String pdfTempDirPath) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");

        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");

        if (connectServer)
        {
            client.setLocalDirectory(pdfTempDirPath);

            boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
            if (openDocument)
            {
                if (client.appendFile(fileName))
                {
                    BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
                    appendFlag = true;
                }
                else {
                    logger.info("文件上传失败:" + client.getMessage());
                }
            }
            else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        }
        else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static List MakeBaobiaoFileType(List fileTypeList)
    {
        fileTypeList.add("KMZZ");
        fileTypeList.add("HSXMZZ");

        return fileTypeList;
    }
}
