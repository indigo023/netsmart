package util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import sun.misc.BASE64Decoder;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlUtil {
    private static String zipPath = null;
    private static String destDir = null;

    public static boolean generateFile(String base64FileStr, String filePath) {
        if (base64FileStr == null) {
            System.out.println(" Nooooooo ");
            return false;
        }

        BASE64Decoder decoder = new BASE64Decoder();

        byte[] byt = null;
        try {
            byt = decoder.decodeBuffer(base64FileStr);
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        int i = 0;
        for (int len = byt.length; i < len; i++) {
            if (byt[i] < 0) {
                int tmp60_58 = i;
                byte[] tmp60_57 = byt;
                tmp60_57[tmp60_58] = ((byte) (tmp60_57[tmp60_58] + 256));
            }
        }

        OutputStream out = null;
        InputStream input = new ByteArrayInputStream(byt);
        try {
            out = new FileOutputStream(filePath);
            byte[] buff = new byte[1024];
            int len = 0;

            while ((len = input.read(buff)) != -1) {
                out.write(buff, 0, len);
            }
        } catch (IOException e) {
            e.printStackTrace();
            try {
                out.flush();
                out.close();
            } catch (IOException a) {
                a.printStackTrace();
            }
        } finally {
            try {
                out.flush();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return true;
    }

    public static Map getDataFromXml(String readFileString) {
        Map xmlMap = new HashMap();

        System.out.println("读取xml....");
        try {
            Document document = DocumentHelper.parseText(readFileString);
            Element root = document.getRootElement();
            return elementToMap(xmlMap, root);
        } catch (DocumentException e) {
            System.out.println("XML格式不正确！！");
        }
        return null;
    }

    private static Map elementToMap(Map xmlMap, Element root) {
        List eles = root.elements();
        if (eles.size() > 0) {
            Map childMap = new HashMap();
            for (int i = 0; i < eles.size(); i++) {
                Element childEle = (Element) eles.get(i);
                String eleName = childEle.getName();
                Object obj = childMap.get(eleName);
                if (obj == null) {
                    elementToMap(childMap, childEle);
                } else if ((obj instanceof Map)) {
                    List eleList = new ArrayList();
                    eleList.add(childMap.remove(eleName));
                    elementToMap(childMap, childEle);
                    eleList.add(childMap.remove(eleName));
                    childMap.put(eleName, eleList);
                } else {
                    elementToMap(childMap, childEle);
                    ((List) obj).add(childMap.remove(eleName));
                    childMap.put(eleName, obj);
                }
            }

            xmlMap.put(root.getName(), childMap);
        } else {
            xmlMap.put(root.getName(), root.getTextTrim());
        }
        return xmlMap;
    }

    public static Map getDataFromXml(String xmlPath, String xmlName, String ajType, DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTran, String field012, boolean flag) {
        HashMap zipDataMap = new HashMap();
        Map dataMap = null;
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(xmlPath, xmlName)));
            if (document != null) {
                String sfzh = null;
                String zjlx = "";
                String xingming = null;
                String sfbm = "";
                String ajCode = "";
                Element flzlElement = null;
                String field01 = document.selectSingleNode("/root/ywlsh").getText().trim();
                String file_type = document.selectSingleNode("/root/pdf_type").getText().trim();
                String ywlxdm = document.selectSingleNode("/root/ywlxdm").getText().trim();
                String ywcsjgdm = document.selectSingleNode("/root/ywcsjgdm").getText().trim();
                String ywrq = document.selectSingleNode("/root/ywrq").getText().trim();
                String ajtm = document.selectSingleNode("/root/ajtm").getText().trim();
                String ywbljgdm = document.selectSingleNode("/root/ywbljgdm").getText().trim();
                String czgyzh = document.selectSingleNode("/root/czgyzh").getText().trim();
                String stmc = document.selectSingleNode("/root/stmc").getText().trim();
                System.out.println("XML中的field01：" + field01 + "--stmc:" + stmc);
                String insertSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NO,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_BRANCH,AJ_TYPE,AJ_SCANBRANCH,AJ_SCANMAN,BUSINESS_CODE,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07) VALUES ('{:AJ_CODE}','{:AJ_NO}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_TYPE}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:BUSINESS_CODE}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}')";

                zipDataMap.put("FIELD01", field012);
                zipDataMap.put("czgyzh", czgyzh);
                String selCnfSql = "";
                if (BasicStringUtil.isNotNullString(field01, file_type, ywlxdm, ywcsjgdm)) {
                    if (BasicStringUtil.isNotNullString(ywrq, ajtm, ywbljgdm, czgyzh)) {
                        if (!dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "'")) {
                            return zipDataMap;
                        }

                        ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "'");

                        zipDataMap.put("AJ_CODE", ajCode);
                        List flzlList1 = document.selectNodes("/root/person_data/person");
                        zipDataMap.put("FLZL_SIZE", String.valueOf(flzlList1.size()));
                        for (int i = 0; i < flzlList1.size(); i++) {
                            flzlElement = (Element) flzlList1.get(i);
                            sfzh = flzlElement.elementTextTrim("zjhm");
                            zipDataMap.put("SFZH-" + i, sfzh);

                            xingming = flzlElement.elementTextTrim("xm");
                            zipDataMap.put("XINGMING-" + i, xingming);
                            sfbm = flzlElement.elementTextTrim("sfbm");
                            zipDataMap.put("SFBM-" + i, sfbm);
                        }

                        if (!flag) {
                            Map signMap = dbTran.getSelectSQLFieldMap("SELECT SIGN_NUM,BS_DATA_NUM,MX_SQL FROM BS_TYPE_CODE_INFO where type_code = '" + file_type + "'");
                            String signNum = (String) signMap.get("SIGN_NUM");
                            String bsDataNum = (String) signMap.get("BS_DATA_NUM");
                            String maxSql = (String) signMap.get("MX_SQL");
                            if (BasicStringUtil.isNotNullString(signNum)) {
                                System.out.println("---解析sign字段---！");
                                int signK = Integer.valueOf(signNum).intValue();
                                String sign = "";
                                HashMap xmlDataMap = new HashMap();
                                xmlDataMap.put("FIELD01", field012);
                                for (int i = 1; i < signK + 1; i++) {
                                    sign = "sign_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");

                                    if (document.selectSingleNode("/root/sign/" + sign) != null) {
                                        xmlDataMap.put(sign.toUpperCase(), document.selectSingleNode("/root/sign/" + sign).getText().trim());
                                    } else {
                                        xmlDataMap.put(sign.toUpperCase(), "");
                                        System.out.println("手写签名时，业务传递的数据xml中，缺失标签: " + sign + " ;双方约定最大的标签字段为：" + "sign_" + signK + ";业务流水号：" + field01 + ";fileType:" + file_type);
                                    }

                                }

                                if (("TQYW_002".equals(file_type)) || ("TQYW_003".equals(file_type)) || ("TQYW_004".equals(file_type)) || ("TQYW_005".equals(file_type)) || ("GJYW_001".equals(file_type)) || ("GJYW_002".equals(file_type)) || ("GJYW_003".equals(file_type)) || ("GJYW_004".equals(file_type)) || ("GJYW_005".equals(file_type)) || ("GJYW_006".equals(file_type)) || ("GJYW_007".equals(file_type)) || ("DKYW_001".equals(file_type)) || ("DKYW_002".equals(file_type)) || ("DKYW_003".equals(file_type)) || ("DKYW_004".equals(file_type)) || ("DKYW_005".equals(file_type)) || ("DKYW_006".equals(file_type)) || ("DKYW_007".equals(file_type)) || ("DKYW_008".equals(file_type)) || ("DKHT_001".equals(file_type)) || ("DKHT_002".equals(file_type))) {
                                    xmlDataMap.put("YEAR", BasicDateUtil.getCurrentYearString());
                                    xmlDataMap.put("MONTH", BasicDateUtil.getCurrentMonthString());
                                    xmlDataMap.put("DAY", BasicDateUtil.getCurrentDayString());
                                }
                                System.out.println("xmlDataMap:" + xmlDataMap);
                                zipDataMap.put("signMap", xmlDataMap);
                                if (BasicStringUtil.isNotNullString(maxSql)) {
                                    if (dbTran.isExistsData("SELECT FIELD01 FROM " + file_type + " WHERE FIELD01='" + field012 + "'")) {
                                        dbTran.ExecuteUpdateOnlyoneSQL("DELETE FROM " + file_type + " WHERE FIELD01='" + field012 + "'");
                                        System.out.println("清除表-" + file_type + "-成功！");
                                    }
                                    if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(maxSql, xmlDataMap))) {
                                        System.out.println(file_type + "表里插入数据成功！");
                                    } else {
                                        System.out.println(file_type + "表里插入数据失败！");
                                    }

                                } else {
                                    System.out.println("BS_TYPE_CODE_INFO表里SQL未进行配置！");
                                }
                            } else {
                                System.out.println("浮动区字段为空！");
                            }

                        } else {
                            System.out.println("YW_006终审");
                        }
                    } else {
                        System.out.println("xml标签中存在空值");
                    }
                } else {
                    System.out.println("xml标签中存在空值");
                }

                System.out.println("FileMergingUtil.getDataFromXml.zipDataMap:" + zipDataMap);
            }
        } catch (DocumentException e) {
            e.printStackTrace();
            zipDataMap = null;
        }

        return zipDataMap;
    }
}