//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package netsmart.lijuan.util;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import org.apache.log4j.Logger;

import java.util.Map;

public class CreateDangHaoUtil {
    public static final Logger logger = Logger.getLogger(CreateDangHaoUtil.class.getName());

    public CreateDangHaoUtil() {
    }

    public String getDangHaoData(String ajCode, DBExecuteTranMgr dbTran) {
        String danghao = "";
        String ajType = dbTran.getFirstSQLFieldValue("select aj_type from loan_main_ajxx where aj_code = '" + ajCode + "' ");
        logger.info("获取到的aj_type为：" + ajType);
        Map dataMap = dbTran.getSelectSQLFieldMap("select aj_branch,aj_year,aj_type,aj_savetime from loan_main_ajxx where aj_code ='" + ajCode + "'");
        //String guidangType = dbTran.getFirstSQLFieldValue("select guidang_type from basic_doc_info where code ='" + ajType + "'");
        String guidangType = dbTran.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code ='" + ajType + "'");
        logger.info("获取到的guidang_type为：" + guidangType);
        String ajBranch = (String)dataMap.get("AJ_BRANCH");
        String ajYear = (String)dataMap.get("AJ_YEAR");
        String saveTime = dbTran.getFirstSQLFieldValue(" select save_code from CNF_DOC_SAVETIME where code ='" + dataMap.get("AJ_SAVETIME") + "' ");
        dataMap.put("GUIDANGTYPE", guidangType);
        dataMap.put("AJBRANCH", ajBranch);
        dataMap.put("AJYEAR", ajYear);
        dataMap.put("SAVETIME", saveTime);
        dataMap.put("DAML", guidangType);
        dataMap.put("AJ_BRANCH", ajBranch);
        dataMap.put("AJ_YEAR", ajYear);
        dataMap.put("AJ_SAVETIME", saveTime);
        Map datamsg = dbTran.ExecuteSelectAllSQL("select regu_desc,regu_class,class_desc,regu_type from archive_regulation where aj_type = '" + guidangType + "' order by item_order");
        logger.info("获取到的datamsg为：" + datamsg);
        boolean dbFlag = false;
        Map regFieldMap = null;
        if (datamsg.size() > 1) {
            for(int i = 1; i < datamsg.size(); ++i) {
                regFieldMap = (Map)datamsg.get(String.valueOf(i));
                logger.info("regFieldMap:" + regFieldMap);
                String regField = (String)regFieldMap.get("REGU_DESC");
                logger.info("获取到的第" + i + "个字段为：" + regField);
                String reguType = (String)regFieldMap.get("REGU_TYPE");
                if ("1".equals(reguType)) {
                    danghao = BasicParamString.getParseString(danghao, dataMap);
                    String selsql = "select fieldid from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' order by fieldid";
                    logger.info("查询语句为：" + selsql);
                    String fieldid = dbTran.getFirstSQLFieldValue(selsql);
                    logger.info("获取到的fielddesc为：" + fieldid);
                    String updateSql;
                    if (BasicStringUtil.isNotNullString(fieldid)) {
                        if (!dbTran.ExecuteUpdateOnlyoneSQL("delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ")) {
                            logger.error("删除临时档号存储表的数据失败了！delete from ARCHIVE_FIELD_IDINFO where fielddesc = '" + danghao + "' and fieldid ='" + fieldid + "' ");
                            dbFlag = false;
                            break;
                        }

                        logger.info("数据处理成功！");
                        danghao = danghao + fieldid;
                        logger.info("生成的档号为：" + danghao);
                        updateSql = "update loan_main_ajxx set dang_hao = '" + danghao + "' where aj_code = '" + ajCode + "'";
                        if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                            logger.error("自动生成档案失败！sql:" + updateSql);
                            dbFlag = false;
                            break;
                        }

                        logger.info("自动生成档案成功！!");
                        dbFlag = true;
                    } else {
                        updateSql = (String)regFieldMap.get("CLASS_DESC");
                        String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);
                        danghao = danghao + BasicStringUtil.fillLeftString(nextValue, Integer.valueOf(updateSql), "0");
                        String autoUpdateSql = "update loan_main_ajxx set dang_hao = '" + danghao + "' where aj_code = '" + ajCode + "'";
                        if (!dbTran.ExecuteUpdateOnlyoneSQL(autoUpdateSql)) {
                            logger.error("自动生成档案失败002！sql:" + updateSql);
                            dbFlag = false;
                            break;
                        }

                        logger.info("自动生成档案成功002！!");
                        dbFlag = true;
                    }
                } else {
                    danghao = danghao + regField;
                }
            }

            if (dbFlag) {
                logger.info("档号生成结束了，数据库提交！档号为：" + danghao);
            } else {
                logger.info("档号生成失败了，数据库回滚！");
                danghao = null;
            }
        } else {
            logger.error("查询到archive_regulation表中没有配置该业务类型，请先进行配置！");
        }

        return danghao;
    }
}
