package netsmart.shangchuanxiazai.util;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import jxl.Cell;
import jxl.Sheet;
import jxl.Workbook;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ExcelDataGuidangUtil {
    private Logger logger = Logger.getLogger(ExcelDataGuidangUtil.class.getName());

    public boolean guidangExcel(String excelFilePath, String excelCode, DBExecuteTranMgr dbTran, Map dzdaDataMap, Map retMap) {
        this.logger.info("开始导入数据----------------");
        boolean flag = false;

        Workbook workbook = null;
        File Inputfile = new File(excelFilePath);
        try {
            FileInputStream fileInputStream = new FileInputStream(Inputfile);
            workbook = Workbook.getWorkbook(fileInputStream);

            Sheet readfirst = workbook.getSheet(0);
            int rows = readfirst.getRows();
            int columns = readfirst.getColumns();

            System.out.println("---rows:---" + rows);
            System.out.println("---columns---" + columns);

            String selCodeSql = "SELECT COLUMN_NUM,FIELD_CODE FROM EXCEL_IMPORT_DATA_INFO WHERE EXCEL_CODE = '" + excelCode + "' order by COLUMN_NUM ";
            Map colCodeDataMap = dbTran.ExecuteSelectSQL2Map(selCodeSql, 0, -1);
            System.out.println("---colCodeDataMap:---" + colCodeDataMap);

            String selNameSql = "SELECT COLUMN_NUM,FIELD_NAME FROM EXCEL_IMPORT_DATA_INFO WHERE EXCEL_CODE = '" + excelCode + "' order by COLUMN_NUM ";
            Map colNameDataMap = dbTran.ExecuteSelectSQL2Map(selNameSql, 0, -1);

            if (checkExcelGuiFan(readfirst, colNameDataMap, retMap)) {
                for (int i = 1; i < rows; i++) {
                    Cell[] cells = readfirst.getRow(i);
                    HashMap codeValueMap = new HashMap();

                    for (int k = 0; k < colCodeDataMap.size(); k++) {
                        codeValueMap.put((String) colCodeDataMap.get(String.valueOf(k)), cells[k].getContents());
                    }

                    if (createAjxxUtil(codeValueMap, dbTran, dzdaDataMap, retMap, i, excelCode)) {
                        flag = true;
                    } else {
                        this.logger.error("档案创建失败了，直接中断！");
                        flag = false;
                        break;
                    }
                }
            } else {
                this.logger.error("EXCEL文件数据与方案" + excelCode + "中不对应！");
            }

        } catch (Exception e) {
            flag = false;
            e.printStackTrace();
            this.logger.error("未知异常001", e);
            retMap.put("message", "未知异常001");
        }
        this.logger.info("结束导入数据----------------");

        return flag;
    }

    private boolean checkExcelGuiFan(Sheet readfirst, Map colNameDataMap, Map retMap) {
        boolean flag = false;
        try {
            String retMsg = "";

            if (checkColumOrder(colNameDataMap, retMap)) {
                Cell[] columCells = readfirst.getRow(0);
                for (int i = 0; i < columCells.length; i++) {
                    if (i + 1 <= colNameDataMap.size()) {
                        String colTitle = columCells[i].getContents();
                        String colName = (String) colNameDataMap.get(String.valueOf(i));
                        if (colName.equalsIgnoreCase(colTitle)) {
                            this.logger.info("excel文档中的列与方案中的列一致：" + colTitle);
                            flag = true;
                        } else {
                            retMsg = "excel文档中的列头【" + colTitle + "】，与excel方案中的列名【" + colName + "】不一致！请调整excel后重试！";
                            this.logger.error(retMsg);
                            retMap.put("message", retMsg);
                            flag = false;
                            break;
                        }
                    } else {
                        this.logger.info("只处理方案表中指定的列！");
                        break;
                    }
                }

            } else {
                this.logger.error("excel方案中，列号不连续，请正确配置导入方案！");
                flag = false;
            }

        } catch (Exception e) {
            flag = false;
            this.logger.error("未知异常002", e);
            retMap.put("message", "未知异常002");
        }
        return flag;
    }

    private boolean checkColumOrder(Map colNameDataMap, Map retMap) {
        boolean flag = true;
        int mapSize = colNameDataMap.size();
        for (int i = 0; i < colNameDataMap.size() - 1; i++) {
            if (BasicStringUtil.isNullString((String) colNameDataMap.get(String.valueOf(i)))) {
                this.logger.error("当前excel导入方案中，列号不连续，缺少列号：" + i);
                retMap.put("message", "当前excel导入方案中，列号不连续，缺少列号：" + i);
                flag = false;
                break;
            }
        }

        return flag;
    }

    public boolean createAjxxUtil(Map codeValueMap, DBExecuteTranMgr dbTran, Map dzdaDataMap, Map retMap, int i, String excelCode) {
        boolean flag = false;
        String sql = "SELECT FIELD_CODE FROM EXCEL_IMPORT_DATA_INFO WHERE COLUMN_NUM IN (SELECT  MAX(COLUMN_NUM) FROM EXCEL_IMPORT_DATA_INFO WHERE EXCEL_CODE = '" + excelCode + "') AND EXCEL_CODE = '" + excelCode + "'";
        String fieldCode = dbTran.getFirstSQLFieldValue(sql);
        String time = (String) codeValueMap.get(fieldCode);
        System.out.println("---codeValueMap---" + codeValueMap);
        System.out.println("---fieldCode---" + fieldCode);
        System.out.println("---time---" + time);
        String ajType = (String) dzdaDataMap.get("AJ_TYPE");
        String ajYear = BasicStringUtil.subString(time, 0, 4);
        Map dataMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = '" + ajType + "'");
        String ajNo = "0000" + dataMap.size();
        String ajCode = ajYear + "000" + ajType + ajNo;
        String ajDate = BasicDateUtil.getCurrentDateString();

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");

        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("AJ_NAME", (String) codeValueMap.get("FIELD04")));
        dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
        dbField.addInsertField(new DbField("AJ_DATE", ajDate));
        dbField.addInsertField(new DbField("AJ_TYPE", ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) dzdaDataMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_NO", ajNo));
        dbField.addInsertField(new DbField("AJ_SCANMAN", (String) dzdaDataMap.get("AJ_SCANMAN")));
        dbField.addInsertField(new DbField("AJ_SAVETIME", "1"));
        dbField.addInsertField(new DbField("AJ_SCANDATE", ajDate));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) dzdaDataMap.get("AJ_SCANBRANCH")));
        dbField.addInsertField(new DbField("AJ_SHARE_ID", "0"));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", "0", "NUMBER"));
        dbField.addInsertField(new DbField("FIELD01", (String) codeValueMap.get("FIELD01")));
        dbField.addInsertField(new DbField("FIELD02", (String) codeValueMap.get("FIELD02")));
        dbField.addInsertField(new DbField("FIELD03", (String) codeValueMap.get("FIELD03")));
        dbField.addInsertField(new DbField("FIELD04", (String) codeValueMap.get("FIELD04")));
        dbField.addInsertField(new DbField("FIELD05", (String) codeValueMap.get("FIELD05")));
        dbField.addInsertField(new DbField("FIELD06", (String) codeValueMap.get("FIELD06")));
        dbField.addInsertField(new DbField("FIELD07", (String) codeValueMap.get("FIELD07")));
        dbField.addInsertField(new DbField("FIELD08", (String) codeValueMap.get("FIELD08")));
        dbField.addInsertField(new DbField("FIELD09", (String) codeValueMap.get("FIELD09")));
        dbField.addInsertField(new DbField("FIELD10", (String) codeValueMap.get("FIELD10")));
        dbField.addInsertField(new DbField("FIELD11", (String) codeValueMap.get("FIELD11")));

        System.out.println(dbField.getInsertSql());

        if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            System.out.println("案卷插入成功！");
            ArrayList<String> jnxxList = new ArrayList<>();
            jnxxList.add("996");
            jnxxList.add("997");
            for (int j = 0; j < jnxxList.size(); j++) {
                if (insertJnxx(dbTran, ajCode, jnxxList.get(j))) {
                    flag = true;
                } else {
                    flag = false;
                    break;
                }
            }

        } else {
            System.out.println("案卷插入失败！" + dbField.getInsertSql());
            flag = false;
        }

        return flag;
    }


    boolean insertJnxx(DBExecuteTranMgr dbTran, String ajCode, String flzlNo) {
        boolean bRet = false;
        String flzlMc = "";

        if ("996".endsWith(flzlNo)) {
            flzlMc = "产权证";
        }
        if ("997".endsWith(flzlNo)) {
            flzlMc = "预告证";
        }

        String selSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;
        if (dbTran.isExistsData(selSql)) {
            logger.info("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
            bRet = true;
        } else {
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT NVL(MAX(ITEM_ORDER),0)+1 FROM  WHERE AJ_CODE='" + ajCode + "'");

            if (BasicStringUtil.isNullString(itemOrder)) {
                itemOrder = "1";
            }
            Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

            logger.info("-----------------------------------fieldMap:" + fieldMap);
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
            dbField.addInsertField(new DbField("AJ_CODE", (String) fieldMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) fieldMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) fieldMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) fieldMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("AJ_ONEEVENT", (String) fieldMap.get("AJ_ONEEVENT")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) fieldMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("JNXX_NO", flzlNo));
            dbField.addInsertField(new DbField("JNXX_TITLE", flzlMc));
            dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder));

            bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
            if (!bRet){
                logger.error("目录插入失败！" + dbField.getInsertSql());
            }
        }

        return bRet;
    }

}