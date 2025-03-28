package netsmart.sixingjiance.service;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import netsmart.sixingjiance.service.util.SixingJianceUtil;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdfoperator.MergeToPdf;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;

public class SixingCheckService {
    public final Logger logger = Logger.getLogger(SixingCheckService.class.getName());

    public Map excute(Map ajMap, String interceptFlag, String jianceHuanjie, HttpServletRequest request) {
        boolean retFlag = false;
        Map retMap = new HashMap<>();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        new SixingJianceUtil();
        String ajCode = (String)ajMap.get("AJ_CODE");
        if (clearMarkDataExistSixing(dbTran, retMap, ajCode)) {
            if (dbTran.isExistsData(" SELECT AJ_CODE FROM BASIC_SIXING_JCBG_INFO WHERE AJ_CODE = '" + ajCode + "' "))
                dbTran.ExecuteUpdateOnlyoneSQL("DELETE FROM BASIC_SIXING_JCBG_INFO WHERE AJ_CODE = '" + ajCode + "' AND JCJD = '" + jianceHuanjie + "' ");
            dbTran.ExecuteUpdateOnlyoneSQL(" INSERT INTO BASIC_SIXING_JCBG_INFO (AJ_CODE,JCJD) VALUES ('" + ajCode + "', '" + jianceHuanjie + "') ");
            String ajType = (String)ajMap.get("AJ_TYPE");
            String jcfaId = dbTran.getFirstSQLFieldValue(" select jcfa_id from check_fangan_business_info where aj_type = '" + ajType + "'  ");
            Map allJcfamxMap = dbTran.ExecuteSelectAllSQL("select id,jcfa_id,sixing_id,flag from check_fangan_jdmx_info where jcfa_id = '" + jcfaId + "'  and sixing_id in (select id from check_sixing_info where  code like '%-%-%' AND code  like '" + jianceHuanjie + "%' ) ");
            if (allJcfamxMap.size() > 1) {
                long start01 = System.currentTimeMillis();
                Map sxjcMap = new HashMap<>();
                sxjcMap.put("succ", Integer.valueOf(0));
                sxjcMap.put("fail", Integer.valueOf(0));
                sxjcMap.put("no", Integer.valueOf(0));
                new HashMap<>();
                new HashMap<>();
                String sixingCode = "";
                String fanganJdMxId = "";
                String checkFunctionCode = "";
                String sixingFlag = "";
                boolean flag = false;
                for (int i = 1; i < allJcfamxMap.size(); i++) {
                    Map tempMap = (Map)allJcfamxMap.get(String.valueOf(i));
                    sixingFlag = (String)tempMap.get("FLAG");
                    Map<Object, Object> messageMap = new HashMap<>();
                    sixingCode = dbTran.getFirstSQLFieldValue("select code from check_sixing_info where id = " + (String)tempMap.get("SIXING_ID"));
                    messageMap.put("SIXING_CODE", sixingCode);
                    messageMap.put("JC_JD", jianceHuanjie);
                    if ("1".equals(sixingFlag)) {
                        fanganJdMxId = (String)tempMap.get("ID");
                        String sxjcId = "select ID,FA_JDMX_ID,CHECK_CODE,FIELD_CODE,CHECK_MAGIC from check_fangan_jdmx_config where fa_jdmx_id = '" + fanganJdMxId + "'";
                        Map alljianceConfigMap = dbTran.ExecuteSelectAllSQL(sxjcId);
                        if (alljianceConfigMap.size() > 1) {
                            for (int k = 1; k < alljianceConfigMap.size(); k++) {
                                Map jianceConfigMap = (Map)alljianceConfigMap.get(String.valueOf(k));
                                checkFunctionCode = (String)jianceConfigMap.get("CHECK_CODE");
                                messageMap.put("FANGAN_MX_ID", fanganJdMxId);
                                messageMap.put("FUNCTION_CODE", checkFunctionCode);
                                if (sxjcClass(dbTran, ajMap, messageMap, checkFunctionCode, request)) {
                                    flag = true;
                                } else {
                                    this.logger.error("四性检测异常了，中断检测程序！");
                                    retMap.put("code", "0");
                                    retMap.put("message", "四性检测异常了，中断检测程序！aj__code:" + ajCode);
                                    flag = false;
                                }
                                if ("true".equalsIgnoreCase(interceptFlag) && "0".equals(messageMap.get("CHECK_CODE"))) {
                                    retMap.putAll(messageMap);
                                    this.logger.info("发现检测失败了，并且由于当前检测可打断，则直接返回检测结果给调用方使用！aj_code:" + ajCode);
                                    return retMap;
                                }
                            }
                        } else {
                            messageMap.put("CHECK_CODE", "3未检测");
                            this.logger.info("没有配置检测内容，无需检测任何内容！");
                            flag = true;
                        }
                    } else {
                        messageMap.put("CHECK_CODE", "3未检测");
                        this.logger.info("该配置想未检测！");
                        flag = true;
                    }
                    if (!flag) {
                        this.logger.error("程序未知异常， 中断退出！");
                        break;
                    }
                    if (!SixingJianceUtil.markCheckResult(messageMap, dbTran, ajCode)) {
                        this.logger.error("记录数据失败了！");
                        retMap.put("code", "0");
                        retMap.put("message", "四性检测异常了，" + sixingCode + "记录一条数据失败！");
                        break;
                    }
                    if (!markJcbg(ajCode, messageMap, dbTran, sxjcMap)) {
                        this.logger.error("四性报告检测数据获取失败了！");
                        retMap.put("code", "0");
                        retMap.put("message", sixingCode + " 四性报告检测数据获取失败了！");
                        break;
                    }
                    this.logger.info("成功检测一条规范明细！");
                    retFlag = true;
                }
                if (retFlag) {
                    if (dbTran.ExecuteUpdateSQL("update BASIC_SIXING_MARK_DATA set over_flag ='1' where aj_code ='" + ajCode + "'  and jc_jd = '" + jianceHuanjie + "'") == 0)
                        this.logger.error("四性检测后，变更状态失败了！");
                    String year = BasicDateUtil.getCurrentYearString();
                    String jcname = dbTran.getFirstSQLFieldValue(" select name from basic_doc_info where code = '" + ajType + "' ");
                    String sxjcId = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)dbTran, "BASIC_SIXING_JCBG_INFO", "DATA01", "always", year + "-" + ajType);
                    sxjcId = BasicStringUtil.fillLeftString(sxjcId, 5, "0");
                    String jcnr = jcname + "四性检测（真实性,可用性,完整性,安全性）";
                    String data14 = "";
                    int suc = ((Integer)sxjcMap.get("succ")).intValue();
                    int fai = ((Integer)sxjcMap.get("fail")).intValue();
                    if (suc + fai > 0) {
                        System.out.println("~~~~~~suc:" + suc + ";fai:" + fai);
                        float a = (suc * 100 / (suc + fai));
                        data14 = String.format("%.1f", new Object[] { Float.valueOf(a) }) + "%";
                        System.out.println("~~~~~~data:" + data14);
                    }
                    long currentTime = System.currentTimeMillis() - start01;
                    int no = ((Integer)sxjcMap.get("no")).intValue();
                    sxjcMap.put("no", Integer.valueOf(no));
                    String updateSql = " update basic_sixing_jcbg_INFO set  data01= '" + year + "-" + ajType + "-" + sxjcId + "'   ,data02='" + jcnr + "', data07='" + jcnr + "',data09='" + currentTime + "毫秒',data10='成功' ,data11='" + sxjcMap.get("no") + "' ,data12='" + sxjcMap.get("succ") + "',data13='" + sxjcMap.get("fail") + "',data14='" + data14 + "'    where aj_code = '" + ajCode + "' AND JCJD = '" + jianceHuanjie + "' ";
                    if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
                        this.logger.error("四性检测更新检测报告表数据失败了！sql:" + updateSql);
                }
                retMap.put("code", "1");
                retMap.put("message", "成功！aj__code:" + ajCode);
                this.logger.info("成功！aj__code:" + ajCode);
            } else {
                this.logger.info("该业务类未配置检测方案，或检测方案中未配置检测明细，无法检测！ajType：" + ajType + ";jcfaId:" + jcfaId);
                retMap.put("code", "0");
                retMap.put("message", "该业务类未配置检测方案，或检测方案中未配置检测明细，无法检测！ajType：" + ajType + ";jcfaId:" + jcfaId);
            }
        } else {
            this.logger.error("档案已检测，结果处理失败了！");
        }
        return retMap;
    }

    public boolean markJcbg(String ajCode, Map messageMap, DBExecuteTranMgr dbTran, Map<String, Integer> sxjcMap) {
        String checkCode = (String)messageMap.get("CHECK_CODE");
        String sixingCode = (String)messageMap.get("SIXING_CODE");
        String columeCode = sixingCode.substring(sixingCode.indexOf("-") + 1);
        columeCode = "SXJC_" + columeCode.replaceAll("-", "_");
        String jcjd = sixingCode.substring(0, sixingCode.indexOf("-"));
        int succ = ((Integer)sxjcMap.get("succ")).intValue();
        int fail = ((Integer)sxjcMap.get("fail")).intValue();
        int no = ((Integer)sxjcMap.get("no")).intValue();
        String ignoSixing = "GD-1-7,GD-1-8,GD-1-9,GD-1-15,GD-1-16,GD-2-1,GD-2-2,GD-2-7,GD-2-8,GD-2-10,GD-3-5,GD-3-7,GD-3-9,GD-4-8,GD-4-9";
        this.logger.info("sixingCode:" + sixingCode);
        if ("1".equals(checkCode)) {
            checkCode = "√";
            if (!ignoSixing.contains(sixingCode))
                succ++;
        } else if ("0".equals(checkCode)) {
            checkCode = "X";
            if (!ignoSixing.contains(sixingCode))
                fail++;
        } else if ("3未检测".equals(checkCode)) {
            checkCode = "\\";
            if (!ignoSixing.contains(sixingCode))
                no++;
        }
        sxjcMap.put("succ", Integer.valueOf(succ));
        sxjcMap.put("fail", Integer.valueOf(fail));
        sxjcMap.put("no", Integer.valueOf(no));
        String updateSql = "update BASIC_SIXING_JCBG_INFO set " + columeCode + " = '" + checkCode + "'  where aj_code = '" + ajCode + "' AND JCJD = '" + jcjd + "'";
        if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
            this.logger.info("获取一条四性检测数据！" + sixingCode + ":" + checkCode);
            return true;
        }
        this.logger.info("获取四性检测报告数据失败了！updateSql:" + updateSql);
        return false;
    }

    public boolean clearMarkDataExistSixing(DBExecuteTranMgr dbTran, Map<String, String> retMap, String ajCode) {
        boolean retFlag = false;
        if (dbTran.isExistsData("select aj_code from BASIC_SIXING_MARK_DATA where aj_code ='" + ajCode + "' ")) {
            if (dbTran.ExecuteUpdateSQL("delete from BASIC_SIXING_MARK_DATA where aj_code = '" + ajCode + "' ") > 0) {
                retFlag = true;
            } else {
                this.logger.error("清空数据失败了！delete from BASIC_SIXING_MARK_DATA where aj_code = '" + ajCode + "' ");
                retMap.put("code", "0");
                retMap.put("message", "四性检测前，备份数据失败了！aj__code:" + ajCode);
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    public boolean sxjcClass(DBExecuteTranMgr dbTran, Map ajMap, Map messageMap, String checkFunctionCode, HttpServletRequest request) {
        try {
            Class<?> c = Class.forName("netsmart.sixingjiance.service.impl.jiancefunction.FUNCTION_" + checkFunctionCode);
            Method method = c.getMethod("sxjc", new Class[] { DBExecuteTranMgr.class, Map.class, Map.class, HttpServletRequest.class });
            return ((Boolean)method.invoke(c.newInstance(), new Object[] { dbTran, ajMap, messageMap, request })).booleanValue();
        } catch (IllegalAccessException var8) {
            var8.printStackTrace();
        } catch (IllegalArgumentException var9) {
            var9.printStackTrace();
        } catch (InvocationTargetException var10) {
            var10.printStackTrace();
        } catch (NoSuchMethodException var11) {
            var11.printStackTrace();
        } catch (SecurityException var12) {
            var12.printStackTrace();
        } catch (ClassNotFoundException var13) {
            var13.printStackTrace();
        } catch (InstantiationException var14) {
            var14.printStackTrace();
        }
        return false;
    }

    public boolean sixingJianceMakePdfAndAppend(String ajCode, DBExecuteTranMgr dbTran, String jianceJiedian, List pdfList) {
        boolean retFlag = false;
        Map dataMap = new HashMap<>();
        if (guhuaUtil(ajCode, dbTran, dataMap, jianceJiedian)) {
            if (guhuaJianceErrJieguoUtil(ajCode, dbTran, dataMap, jianceJiedian)) {
                if (guhuaDzdaHebingGuhuaErrJieguo(ajCode, dataMap)) {
                    if (createSixingJnxxUtil(ajCode, dbTran, dataMap)) {
                        if (appendFileUtil(ajCode, dbTran, dataMap)) {
                            retFlag = true;
                            this.logger.info("文件上传成功了！");
                            pdfList.add(dataMap.get("FILE_PATH_NAME"));
                        } else {
                            this.logger.error("文件上传失败了！aj_code:" + ajCode);
                        }
                    } else {
                        this.logger.error("固化文件后，创建存放档案的目录失败了！aj_code:" + ajCode);
                    }
                } else {
                    this.logger.error(" 合并检测报告与检测结果错误附录失败了！aj_code:" + ajCode);
                }
            } else {
                this.logger.error(" 固化检测错误文件失败了！aj_code:" + ajCode);
            }
        } else {
            this.logger.error(" 固化检测报告文件失败了！aj_code:" + ajCode);
        }
        return retFlag;
    }

    private boolean guhuaDzdaHebingGuhuaErrJieguo(String ajCode, Map<String, String> dataMap) {
        MergeToPdf pdfUtil = new MergeToPdf();
        pdfUtil.clearPdfPath();
        String baogaoPdf = (String)dataMap.get("FILE_PATH_NAME");
        String errorPdf = (String)dataMap.get("FILE_PATH_NAME_ERROR");
        if (BasicStringUtil.isNotNullString(baogaoPdf, errorPdf)) {
            pdfUtil.addPdfPath(baogaoPdf);
            pdfUtil.addPdfPath(errorPdf);
            if (pdfUtil.vcPdfFile.size() > 0) {
                String newPdfPathName = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp", ajCode);
                if (BasicFileUtil.makeDirectory(newPdfPathName)) {
                    String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
                    newPdfPathName = BasicFileUtil.getMakeFilePath(newPdfPathName, fileName);
                    if (pdfUtil.mergePdfFile(newPdfPathName)) {
                        dataMap.put("FILE_PATH_NAME", newPdfPathName);
                    } else {
                        this.logger.error("PDF合并失败了！");
                    }
                }
            }
        } else {
            this.logger.error("待合并PDF并不存在！dataMap：" + dataMap);
        }
        return true;
    }

    private boolean guhuaJianceErrJieguoUtil(String ajCode, DBExecuteTranMgr dbTran, Map<String, String> dataMap, String jianceJiedian) {
        boolean retFlag = false;
        String fileNamePath = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp");
        String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
        dataMap.put("FILE_PATH_NAME_ERROR", BasicFileUtil.getMakeFilePath(fileNamePath, fileName));
        File ghPdfFile = new File(BasicFileUtil.getMakeFilePath(fileNamePath, fileName));
        Map<Object, Object> paramMap = new HashMap<>();
        paramMap.put("AJ_CODE", ajCode);
        paramMap.put("JCJD", jianceJiedian);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode("ERR_JCBGQD");
        retFlag = tmpField.writePdfTemplateFile(ghPdfFile, paramMap);
        if (!retFlag)
            this.logger.info("000-------固化失败了！" + tmpField.getMessage());
        return retFlag;
    }

    private boolean appendFileUtil(String ajCode, DBExecuteTranMgr dbTran, Map dataMap) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            String jnxxNo = (String)dataMap.get("JNXX_NO");
            this.logger.info("准备打开文档 dataMap：" + dataMap + ";----------ajCode:" + ajCode + ";--------jnxxNo:" + jnxxNo);
            boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
            if (openDocument) {
                if (client.appendFile((String)dataMap.get("FILE_PATH_NAME"))) {
                    appendFlag = true;
                } else {
                    this.logger.info("文件上传失败:" + client.getMessage());
                }
            } else {
                this.logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            this.logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    private boolean createSixingJnxxUtil(String ajCode, DBExecuteTranMgr dbTran, Map<String, String> dataMap) {
        boolean retFlag = false;
        String jnxxTitle = "四性检测报告";
        String jnxxNo = dbTran.getFirstSQLFieldValue(" select jnxx_no from loan_main_jnxx where aj_code = '" + ajCode + "' and jnxx_title = '" + jnxxTitle + "' ");
        if (BasicStringUtil.isNullString(jnxxNo)) {
            jnxxNo = "900000";
            if (dbTran.isExistsData("select aj_code from loan_main_jnxx where aj_code = '" + ajCode + "' and jnxx_no = " + jnxxNo))
                jnxxNo = dbTran.getFirstSQLFieldValue("select (max(jnxx_no) +1) from loan_main_jnxx where aj_code = '" + ajCode + "' ");
            dbTran.getFirstSQLFieldValue("select 1+max(item_order) from loan_main_jnxx where aj_code = '" + ajCode + "' ");
            Map<String, String> ajMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code = '" + ajCode + "' ");
            ajMap.put("ITEM_ORDER", "900000");
            ajMap.put("JNXX_TITLE", jnxxTitle);
            ajMap.put("JNXX_NO", jnxxNo);
            String insertJnxxSql = " INSERT INTO LOAN_MAIN_JNXX (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_TITLE)  values ('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_TITLE}') ";
            if (dbTran.beginTran())
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxxSql, ajMap))) {
                    dataMap.put("JNXX_NO", jnxxNo);
                    this.logger.info("档案目录添加成功jnxxNo：" + jnxxNo);
                    retFlag = true;
                    dbTran.commitTran();
                } else {
                    this.logger.error(" 档案创建失败了！ " + insertJnxxSql);
                    dbTran.roolbackTran();
                }
        } else {
            dataMap.put("JNXX_NO", jnxxNo);
            this.logger.info("档案目录已存在jnxxNo：" + jnxxNo);
            retFlag = true;
        }
        return retFlag;
    }

    public boolean updateSixingcheckDate(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        Map ywMap = dbTran.ExecuteSelectAllSQL("select * from check_sixing_info where  code like '%-%-%' AND code  like 'GD%' ");
        String jcjd = "";
        if (ywMap.size() > 1) {
            new HashMap<>();
            for (int j = 1; j < ywMap.size(); j++) {
                Map dataMap1 = (Map)ywMap.get(String.valueOf(j));
                String sixingCode = (String)dataMap1.get("CODE");
                String columeCode = sixingCode.substring(sixingCode.indexOf("-") + 1);
                columeCode = "SXJC_" + columeCode.replaceAll("-", "_");
                jcjd = sixingCode.substring(0, sixingCode.indexOf("-"));
                String updateSql = "update BASIC_SIXING_JCBG_INFO set " + columeCode + " = 'X'  where aj_code = '" + ajCode + "' AND JCJD = '" + jcjd + "'";
                this.logger.info("更新检测明细sql：" + updateSql);
                if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                    retFlag = false;
                    break;
                }
                retFlag = true;
            }
        }
        if (retFlag) {
            retFlag = false;
            String sql1 = "update basic_sixing_mark_data set OVER_FLAG='1', CHECK_FLAG='0',CHECK_DESC='文件数量为0，检测不通过！' where aj_code = '" + ajCode + "' AND JC_JD = '" + jcjd + "'";
            String sql = "UPDATE basic_sixing_jcbg_info SET data11='0',data12='0',data13='28',data14='0.0%' where aj_code = '" + ajCode + "' AND JCJD = '" + jcjd + "'";
            if (dbTran.ExecuteUpdateOnlyoneSQL(sql) && dbTran.ExecuteUpdateOnlyoneSQL(sql1)) {
                retFlag = true;
                this.logger.info(ajCode + "更新检测结果成功!");
            } else {
                this.logger.info(ajCode + "更新检测结果失败!");
            }
        } else {
            this.logger.info(ajCode + "更新检测明细失败!");
        }
        return retFlag;
    }

    private boolean guhuaUtil(String ajCode, DBExecuteTranMgr dbTran, Map<String, String> dataMap, String jianceJiedian) {
        boolean retFlag = false;
        String fileNamePath = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp");
        String fileName = System.currentTimeMillis() + ".pdf";
        dataMap.put("FILE_PATH_NAME", BasicFileUtil.getMakeFilePath(fileNamePath, fileName));
        File ghPdfFile = new File(BasicFileUtil.getMakeFilePath(fileNamePath, fileName));
        Map<Object, Object> paramMap = new HashMap<>();
        paramMap.put("AJ_CODE", ajCode);
        paramMap.put("JCJD", jianceJiedian);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(jianceJiedian + "_SXJC");
        retFlag = tmpField.writePdfTemplateFile(ghPdfFile, paramMap);
        if (!retFlag)
            this.logger.info("---------固化失败了！" + tmpField.getMessage());
        return retFlag;
    }

    public static void main(String[] args) {
        String data14 = String.valueOf(0);
        System.out.println("14%");
        String str = "szg123";
        System.out.println(str.substring(0, 3));
    }

    public String heBingPdfUtil(List<String> pdfList, Map<String, String> guhuaMap) {
        System.out.println("%%%%%%%%%%%%%_________________________________________))))))))))))))---------------------pdfList:" + pdfList);
        String newPdfPathName = "";
        if (pdfList.size() > 0) {
            String pdfPathName = "";
            MergeToPdf pdfUtil = new MergeToPdf();
            pdfUtil.clearPdfPath();
            guhuaMap.put("JC_BS", String.valueOf(pdfList.size()));
            Map<Object, Object> dataMap = new HashMap<>();
            dataMap.putAll(guhuaMap);
            String fengmianPdfPathName = guhuaPdfFengmianUtil(dataMap);
            if (BasicStringUtil.isNotNullString(fengmianPdfPathName))
                pdfUtil.addPdfPath(fengmianPdfPathName);
            System.out.println("9999999999999----------------------------------999999999999999999999999999999--------------:" + fengmianPdfPathName);
            for (int i = 0; i < pdfList.size(); i++) {
                pdfPathName = pdfList.get(i);
                pdfUtil.addPdfPath(pdfPathName);
            }
            if (pdfUtil.vcPdfFile.size() > 0) {
                newPdfPathName = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp");
                if (BasicFileUtil.makeDirectory(newPdfPathName)) {
                    String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
                    newPdfPathName = BasicFileUtil.getMakeFilePath(newPdfPathName, fileName);
                    if (pdfUtil.mergePdfFile(newPdfPathName))
                        return fileName;
                }
            }
        } else {
            this.logger.info("没有文件需要固化！-----------------------------------");
        }
        return null;
    }

    private String guhuaPdfFengmianUtil(Map dataMap) {
        String fileNamePath = BasicFileUtil.getMakeFilePath(SixingJianceUtil.getRootPath(), "temp");
        String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
        fileNamePath = BasicFileUtil.getMakeFilePath(fileNamePath, fileName);
        File ghPdfFile = new File(fileNamePath);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode("PLFM_SXJC");
        boolean retFlag = tmpField.writePdfTemplateFile(ghPdfFile, dataMap);
        if (retFlag)
            return fileNamePath;
        this.logger.error("PDF检测封面固化失败了！------：" + tmpField.getMessage());
        return null;
    }
}
