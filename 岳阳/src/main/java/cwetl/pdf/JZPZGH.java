package cwetl.pdf;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import cwetl.util.BusUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class JZPZGH {
    private static Logger logger = Logger.getLogger(JZPZGH.class.getName());

    public boolean ghTyjzpzSheetPdf(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate, String businessCode, String fileType) {
        boolean ghFlag = false;
        String selectSql = "";
        if (BasicStringUtil.isNullString(doDate)) {
            doDate = BasicDateUtil.getBeforeDateString();
            selectSql = "select * from bs_jzpz01_float where jzrq = '" + doDate + "' and (dzda_flag is null or dzda_flag != '1') order by pzid";
        } else if ("全部日期".equals(doDate)) {
            selectSql = "select * from bs_jzpz01_float where  dzda_flag is null or dzda_flag != '1' order by pzid";
        } else {
            if (doDate.length() == 6) {
                selectSql = "select * from bs_jzpz01_float where jzrq like '%" + doDate + "%' and (dzda_flag is null or dzda_flag != '1') order by pzid";
            } else if (doDate.length() == 8) {
                selectSql = "select * from bs_jzpz01_float where jzrq = '" + doDate + "' and (dzda_flag is null or dzda_flag != '1') order by pzid";
            } else {
                System.out.println("日期格式有误,仅支持月份或日期,YYYYMM或YYYYMMDD,当前备注为:" + doDate);
            }
        }
        String ajType = dbTran.getFirstSQLFieldValue(
                "select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='" +
                        businessCode + "')");


//        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, JZPZGH.class.getName());

        Map result = DBExecuteMgr.ExecuteSelectAllSQL(selectSql);
        System.out.println("结果为: " + result);

        Map map = new HashMap();
        for (int i = 1; i < result.size(); i++) {
            map = (Map) result.get(String.valueOf(i));
            if (map.size() > 1) {
//                jfje = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("select JIEFANG from BS_JZPZ_GRID where JZPZID='{:JZPZID}' AND JZRQ='{:JZRQ}'", map));
//                dfje = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("select DAIFANG from BS_JZPZ_GRID where JZPZID='{:JZPZID}' AND JZRQ='{:JZRQ}'", map));
//                zhaiyao = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("select ZHAIYAO from BS_JZPZ_GRID where JZPZID='{:JZPZID}' AND JZRQ='{:JZRQ}'", map));
//                kemu = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("select KEMU from BS_JZPZ_GRID where JZPZID='{:JZPZID}' AND JZRQ='{:JZRQ}'", map));
//
//                System.out.println("1" + jfje);
//                System.out.println("2" + dfje);
//                System.out.println("3" + zhaiyao);
//                System.out.println("4" + kemu);
//
//                dataMap.put("JIEFANG", jfje);
//                dataMap.put("DAIFANG", dfje);
//                dataMap.put("ZHAIYAO", zhaiyao);
//                dataMap.put("KEMU", kemu);


                if (ghcaiwu(dbTran, map, businessCode, ajType, fileType)) {
                    ghFlag = true;
                } else {
                    System.out.println("固化失败了。。。。");
                }
            } else {
                logger.info("当天不存在通用记账凭证需固化！");
                ghFlag = false;
            }


        }


        return ghFlag;
    }

    private boolean ghcaiwu(DBExecuteTranMgr dbTran, Map dataMap, String businessCode, String ajType, String fileType) {
        boolean createFlag = false;
        boolean ghFlag = false;
        String PZID = (String) dataMap.get("PZID");
        String field02 = (String) dataMap.get("JZRQ");
        System.out.println("pzid=" + PZID);
        String ajCode = dbTran.getFirstSQLFieldValue("select t.aj_code from loan_main_ajxx t where t.field01='" + PZID + "' and t.aj_Type='" + ajType + "' and t.field02='" + field02 + "'");
        if (BasicStringUtil.isNotNullString(ajCode)) {
            docClient client = getDocClient();
            if (client != null) {
                client.deleteMultDocument(ajCode);
                client.disConnectServer();
                logger.info("删除历史档案成功");
                createFlag = createDaySheetAjxxJnxx(dbTran, dataMap, businessCode, ajType);

            } else {
                logger.error("文档服务连接失败" + client.getMessage());

            }
        } else {
            createFlag = createDaySheetAjxxJnxx(dbTran, dataMap, businessCode, ajType);
        }

        if (createFlag) {
            Map ajxxMap = BusUtil.getAjxxMap(dbTran, PZID, ajType);
            ajCode = (String) ajxxMap.get("AJ_CODE");
            String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE = '" + ajType + "' ");
            if (!BusUtil.createJnxx(ajCode, jnxxNo, dbTran, ajType)) {
                ghFlag = false;
                logger.error("核对单案卷创建案卷成功后，创建目录清单失败了！");
            }

            String pdfTempDirPath = BasicFileUtil.getMakeFilePath(BusUtil.getRootPath(), "temp", ajCode);
            if (BusUtil.createPdfTempDir(pdfTempDirPath)) {
                String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
                if (createDaySheetPdf(dataMap, pdfTempDirPath, fileName, fileType)) {
                    if (BusUtil.appendSheetPdfFile(ajCode, jnxxNo, fileName, pdfTempDirPath)) {
                        System.out.println("上传成功了!");
                        if (dbTran.ExecuteUpdateOnlyoneSQL("update bs_jzpz01_float set dzda_flag='1' ,do_date=to_char(sysdate,'yyyymmdd') where pzid='" + PZID + "' and jzrq ='" + field02 + "'")) {
                            System.out.println("修改dzda_flag成功!");
                        }
                        ghFlag = true;
                    } else {
                        ghFlag = false;
                        logger.error("上传记账凭证失败！");
                    }

                } else {
                    ghFlag = false;
                    logger.error("固化记账凭证失败！");
                }

            } else {
                ghFlag = false;
                logger.error("创建pdf文件上级文件夹失败！");
            }
        } else {
            ghFlag = false;
            logger.info("核对单案卷创建失败！");
        }
        return ghFlag;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }

    private boolean createDaySheetPdf(Map dataMap, String pdfTempDirPath, String fileName, String fileType) {
        boolean createFlag = false;

        String stg = (String) dataMap.get("JZRQ");

        String stn = stg.replaceAll("(.{4})", "$1年");
        String stni = stn.replaceAll("(.{7})", "$1月");
        String sop2 = stni.substring(0, stni.length() - 1);
        StringBuffer sb = new StringBuffer();

        String newDate = String.valueOf(sb.append(sop2).insert(10, "日"));

        dataMap.put("JZRQ", newDate);


        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileType);
        File ghPdfFile = new File(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
        createFlag = tmpField.writePdfTemplateFile(ghPdfFile, dataMap);

        return createFlag;

    }

    private boolean createDaySheetAjxxJnxx(DBExecuteTranMgr dbTran, Map dataMap, String businessCode, String ajType) {

        boolean createFlag = false;
        String field03 = businessCode;
        String field01 = (String) dataMap.get("PZID");
        String jzpzh = (String) dataMap.get("JZPZH");
        String jzpzid = (String) dataMap.get("PZID");
        String ajBranch = "999";
        String ajScanBranch = "999";
        String ajdate = (String) dataMap.get("JZRQ");
        String ajYear = ajdate.substring(0, 4);

        String ajName = "记" + jzpzh + "号";

        Map ajxxMap = new HashMap();
        ajxxMap.put("AJ_NAME", ajName);
        ajxxMap.put("AJ_BRANCH", ajBranch);
        ajxxMap.put("AJ_SCANBRANCH", ajScanBranch);
        ajxxMap.put("AJ_DATE", ajdate);
        ajxxMap.put("AJ_YEAR", ajYear);

        ajxxMap.put("FIELD01", jzpzid);
        ajxxMap.put("FIELD02", ajdate);
        ajxxMap.put("FIELD03", field03);
        ajxxMap.put("FIELD04", jzpzh);


        RSMemoryMgr mgr = new RSMemoryMgr();
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(dbTran);
        if (BasicStringUtil.isNotNullString(field01)) {
            if (BasicStringUtil.isNotNullString(businessCode)) {
                if (BasicStringUtil.isNotNullString(ajType)) {
                    if (BasicStringUtil.isNotNullString(ajName)) {
                        if (ajxxJnxx.createDocument(businessCode, ajxxMap, mgr)) {
                            createFlag = true;
                            logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                        } else {
                            logger.info("流水号(field01)为" + field01 + "的档案创建失败！  ajxxMap：" + ajxxMap);
                        }
                    } else {
                        logger.info("案卷名(aj_name)为空！");
                    }
                } else {
                    logger.info("业务代码" + businessCode + "对应的档案类型(aj_type)未定义！");
                }
            } else {
                logger.info("业务代码" + businessCode + "为空！");
            }
        } else {
            logger.info("field01:" + field01 + "凭证号号为空,案卷创建失败");
        }
        return createFlag;
    }
}
