package netsmart.abbyy;

import UserMgr.LoginUtil;
import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import netsmart.abbyy.service.util.AJxxProcess;
import netsmart.abbyy.service.util.ToNumber;
import netsmart.fourthparadigm.service.FourthParadigmService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

@Controller
@CrossOrigin(origins = {"*"}, maxAge = 3600L)
@RequestMapping({"/netsmart/abbyy/OutterController"})
public class OutterController {
    private DBExecuteTranMgr dbTran = new DBExecuteTranMgr("netsmart.abbyy.OutterController");

    Logger logger = Logger.getLogger(getClass());

    @RequestMapping(value = {"/deleteOne"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String deleteOne(HttpServletRequest request) {
        String userCode = request.getParameter("USER_CODE");
        String relationId = request.getParameter("RELATION_ID");
        String tmpfield01 = request.getParameter("TMPFIELD01");
        String fileName = request.getParameter("FILE_NAME");
        if (BasicStringUtil.isNull4String(userCode, relationId, tmpfield01, fileName))
            return getResponse(false, "参数缺失", null);
        String selNodeSql = "SELECT * FROM OCR_RECOGNIZE_DATA_DETAILS WHERE USER_CODE='" + userCode + "' AND RELATION_ID =" + relationId + " AND TMPFIELD01='" + tmpfield01 + "' ";
        String delMasterSql = "DELETE OCR_RECOGNIZE_DATA WHERE USER_CODE='" + userCode + "' AND RELATION_ID =" + relationId + " AND TMPFIELD01='" + tmpfield01 + "' ";
        String delNodeSql = "DELETE OCR_RECOGNIZE_DATA_DETAILS WHERE USER_CODE='" + userCode + "' AND RELATION_ID =" + relationId + " AND TMPFIELD01='" + tmpfield01 + "' AND FILE_NAME='" + fileName + "'";
        Map selectNodeMap = this.dbTran.ExecuteSelectAllSQL(selNodeSql);
        if (this.dbTran.beginTran("netsmart.abbyy.OutterController.deleteOne")) {
            if (selectNodeMap.size() > 2 && this.dbTran.ExecuteUpdateOnlyoneSQL(delNodeSql)) {
                this.dbTran.commitTran();
                return getResponse(true, "子表-删除一条数据成功", null);
            }
            if (selectNodeMap.size() == 2 && this.dbTran.ExecuteUpdateOnlyoneSQL(delMasterSql) && this.dbTran.ExecuteUpdateOnlyoneSQL(delNodeSql)) {
                this.dbTran.commitTran();
                return getResponse(true, "子表和主表-删除成功", null);
            }
            if (selectNodeMap.size() == 1 && this.dbTran.ExecuteUpdateOnlyoneSQL(delMasterSql)) {
                this.dbTran.commitTran();
                return getResponse(true, "子表无数据，删除主表成功", null);
            }
            this.dbTran.roolbackTran();
            return getResponse(false, "删除失败！", null);
        }
        this.dbTran.roolbackTran();
        return getResponse(false, "执行删除失败！事务开启失败", null);
    }

    public static String fileToBase64(String filePath) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FileInputStream fin = null;
        try {
            fin = new FileInputStream(filePath);
            byte[] bytes = new byte[1024];
            int read;
            while ((read = fin.read(bytes)) > 0)
                out.write(bytes, 0, read);
            bytes = out.toByteArray();
            fin.close();
            out.close();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fin != null)
                    fin.close();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private String getResponse(boolean flag, String message, Object data) {
        Map<Object, Object> res = new HashMap<>();
        res.put("flag", Boolean.valueOf(flag));
        res.put("message", message);
        if (data != null)
            res.put("data", data);
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping({"/intoOcrMode"})
    public String intoOcrMode(HttpServletRequest request) {
        String userCode = request.getParameter("CZGYZH");
        String businessCode = request.getParameter("YWLXDM");
        String tmpfield01 = request.getParameter("LSLSH");
        System.out.println("userCode:" + userCode + ";businessCode:" + businessCode + ";LSLSH:" + tmpfield01);
        if (!BasicStringUtil.isNotNullString(userCode, businessCode, tmpfield01)) {
            request.setAttribute("RequestErrorMessage", String.valueOf(userCode) + "参数错误！或者其他参数缺少！");
            return "forward:/UserLogin.jsp";
        }
        String temp = (String) request.getSession().getAttribute("SessionUserCode");
        if (BasicStringUtil.isNullString(temp) && !(new LoginUtil()).AutoLogin(request, userCode, true)) {
            this.logger.error("开启OCR识别页面：userCode=" + userCode + "，后台登录失败，检查本系统是否有此用户信息！");
            request.setAttribute("RequestErrorMessage", "自动登录失败！");
            return "forward:/UserLogin.jsp";
        }
        String ajCode = String.valueOf(systemConfigMgr.getConfigString("ocrTempAjcodePrefix")) + BasicDateUtil.getCurrentDateString() + (new Date()).getTime();
        if (!(new AJxxProcess(ajCode, userCode, businessCode, null, null)).createAjxxAndJnxx()) {
            request.setAttribute("RequestErrorMessage", String.valueOf(ajCode) + "." + userCode + "." + businessCode + "案卷创建失败！");
            return "forward:/netsmart/abbyy/index_new.jsp";
        }
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT A.CODE FROM BASIC_DOC_INFO A ");
        sb.append(" JOIN BASIC_DOC_BUSINESS B ON A.ID = B.DOC_ID ");
        sb.append(" WHERE B.BUSINESS_CODE = '" + businessCode + "'");
        String docCode = DBExecuteMgr.getFirstSQLFieldValue(sb.toString());
        if (BasicStringUtil.isNullString(docCode)) {
            request.setAttribute("RequestErrorMessage", "匹配该业务类型代码 businessCode=" + businessCode + " 的文档类型未找到！");
            return "forward:/netsmart/abbyy/index_new.jsp";
        }
        sb.setLength(0);
        sb.append("SELECT A.ID, B.CODE, B.NAME, A.DESCS, A.JNXX_NO, A.DOC_CODE, B.FIELDS ");
        sb.append("FROM DOCTYPE_LICENSE_RELATION A ");
        sb.append("JOIN LICENSE_INFO B ON A.LICENSE_CODE = B.CODE ");
        sb.append("WHERE A.DOC_CODE='" + docCode + "' ORDER BY A.ITEM_ORDER");
        List list = DBExecuteMgr.ExecuteSelectAllSQL2List(sb.toString());
        Map<Object, Object> ocrData = new HashMap<>();
        ocrData.put("ajCode", ajCode);
        ocrData.put("userCode", userCode);
        ocrData.put("businessCode", businessCode);
        ocrData.put("docCode", docCode);
        ocrData.put("tmpfield01", tmpfield01);
        ocrData.put("modulList", list);
        request.setAttribute("ocrData", JSONObject.fromObject(ocrData).toString());
        return "forward:/netsmart/abbyy/index_new.jsp";
    }

    @RequestMapping(value = {"/htmlGetOcrData"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String htmlGetOcrData(HttpServletRequest request) {
        logger.info("htmlGetOcrData...");
        String userCode = request.getParameter("CZGYZH");
        String businessCode = request.getParameter("YWLXDM");
        String tmpfield01 = request.getParameter("LSLSH");
        String ajCode = request.getParameter("AJ_CODE");

        logger.info("userCode = " + userCode + ";businessCode = " + businessCode + ";LSLSH = " + tmpfield01 + ";ajCode = " + ajCode);
        if (!BasicStringUtil.isNotNullString(userCode, businessCode, tmpfield01, ajCode)) {
            request.setAttribute("RequestErrorMessage", userCode + "参数错误！或者其他参数缺少！");
            return "forward:/UserLogin.jsp";
        }
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT A.CODE FROM BASIC_DOC_INFO A ");
        sb.append(" JOIN BASIC_DOC_BUSINESS B ON A.ID = B.DOC_ID ");
        sb.append(" WHERE B.BUSINESS_CODE = '" + businessCode + "'");
        String docCode = DBExecuteMgr.getFirstSQLFieldValue(sb.toString());

        sb.setLength(0);
        sb.append("SELECT A.ID, B.CODE, B.NAME, A.DESCS, A.JNXX_NO, A.DOC_CODE, B.FIELDS ");
        sb.append("FROM DOCTYPE_LICENSE_RELATION A ");
        sb.append("JOIN LICENSE_INFO B ON A.LICENSE_CODE = B.CODE ");
        sb.append("WHERE A.DOC_CODE='" + docCode + "' ORDER BY A.ITEM_ORDER");
        List list = DBExecuteMgr.ExecuteSelectAllSQL2List(sb.toString());
        Map<Object, Object> ocrData = new HashMap<>();
        ocrData.put("ajCode", ajCode);
        ocrData.put("userCode", userCode);
        ocrData.put("businessCode", businessCode);
        ocrData.put("docCode", docCode);
        ocrData.put("tmpfield01", tmpfield01);
        ocrData.put("modulList", list);
        return JSONObject.fromObject(ocrData).toString();
    }

    public static void main(String[] args) {
        String FILE_BASE64 = fileToBase64("E:\\图片\\jay2.png");
        System.out.println("FILE_BASE64:" + FILE_BASE64);

        FILE_BASE64 = "data:image/png;base64,/" + FILE_BASE64;


    }

    @RequestMapping(value = {"/ocrDiscern"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String ocrDiscern(MultipartFile ocrImg, HttpServletRequest request) throws IOException {
        /*String classPath = OutterController.class.getClassLoader().getResource("/").getPath();
        String savePath = BasicFileUtil.getMakeStandardFilePath(BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath)), "temp", ocrImg.getOriginalFilename());
        ocrImg.transferTo(new File(savePath));
        System.out.println("上传文件临时存放路径:" + savePath);
        String FILE_BASE64 = fileToBase64(savePath);
        if (BasicStringUtil.isNullString(FILE_BASE64))
            System.out.println("文件转base64失败！");
        */
        String FILE_BASE64 = request.getParameter("FILE_BASE64");
        System.out.println("FILE_BASE64:" + FILE_BASE64.length());
        String docCode = request.getParameter("DOC_CODE");
        String userCode = request.getParameter("USER_CODE");
        String cerCode = request.getParameter("LICENSE_CODE");
        String ajCode = request.getParameter("AJ_CODE");
        String relationId = request.getParameter("RELATION_ID");
        String tmpfield01 = request.getParameter("TMPFIELD01");
        String FILE_NAME = request.getParameter("FILE_NAME");
        if (BasicStringUtil.isNull4String(docCode, userCode, cerCode, ajCode)) {
            System.out.println(String.valueOf(docCode) + "," + userCode + "," + cerCode + "," + ajCode);
            return getResponse(false, "DOC_CODE, USER_CODE, LICENSE_CODE, AJ_CODE 数据有缺失！", null);
        }
        if (BasicStringUtil.isNull3String(relationId, tmpfield01, FILE_NAME)) {
            System.out.println(String.valueOf(relationId) + "," + tmpfield01 + "," + FILE_NAME);
            return getResponse(false, "RELATION_ID, TMPFIELD01, FILE_NAME  数据有缺失！", null);
        }
        this.logger.info("【" + userCode + "__" + docCode + "__" + cerCode + "_tmpfield01:" + tmpfield01 + "】准备OCR识别---");
        String ocrDiscern = null;
        String ocrClassify = "OTHER";
        String classify = this.dbTran.getFirstSQLFieldValue("SELECT CLASSIFY FROM OCR_FENLEI WHERE MBDM='" + cerCode + "'");
        if (BasicStringUtil.isNotNullString(classify)) {
            ocrClassify = FourthParadigmService.ocrClassify2(FILE_BASE64, classify);
            System.out.println("先分类 :classify=" + classify + ",  再以模板 ocrClassify=" + ocrClassify + "识别提取");
            ocrDiscern = FourthParadigmService.ocrDiscern_base64(FILE_BASE64, ocrClassify);
        } else {
            System.out.println("直接用模板 :cerCode=" + cerCode + "识别提取");
            ocrDiscern = FourthParadigmService.ocrDiscern_base64(FILE_BASE64, cerCode);
        }
        if (ocrDiscern != null && !ocrDiscern.equals("null")) {
            JSONObject json = JSONObject.fromObject(ocrDiscern);
            List<Map> dataList = (List) json.get("data");
            List<String> posList = (List) json.get("boxes");
            Map dic = DBExecuteMgr.ExecuteSelectSQL2Map("SELECT NAME,CODE FROM TEMPLATE WHERE PLATE = '" + cerCode + "' ", 0, -1);
            System.out.println("字典 :" + dic);
            Map<Object, Object> main = new HashMap<>();
            main.put("TYPE", cerCode);
            Map<String, String> map = null;
            for (int i = 0; i < dataList.size(); i++) {
                map = dataList.get(i);
                String ch_name = String.valueOf(map.get("element_name"));
                String en_name = (String) dic.get(ch_name);
                if (BasicStringUtil.isNotNullString(en_name)) {
                    String value = String.valueOf(map.get("element_value"));
                    value = (value != null) ? value.trim() : "";
                    map.put("name", en_name);
                    map.put("value", value);
                    main.put(en_name, value);
                    map.remove("element_name");
                    map.remove("element_value");
                    map.put("postion", posList.get(i));
                }
            }
            if ("GFHT".equals(cerCode) && BasicStringUtil.isNotNullString((String) main.get("FIELD02"))) {
                String gfhtfhdz = (String) main.get("FIELD02");
                String regEx = "_";
                String str1 = "";
                if (gfhtfhdz.contains("坐落于:"))
                    str1 = gfhtfhdz.substring(0, gfhtfhdz.indexOf(":"));
                if (gfhtfhdz.contains("坐落于") && !gfhtfhdz.contains("坐落于:"))
                    str1 = gfhtfhdz.substring(0, gfhtfhdz.indexOf("于"));
                if (BasicStringUtil.isNotNullString(gfhtfhdz)) {
                    gfhtfhdz = gfhtfhdz.substring(str1.length(), gfhtfhdz.length());
                    gfhtfhdz = gfhtfhdz.replaceAll(regEx, "");
                    if (gfhtfhdz.contains("地块"))
                        gfhtfhdz = gfhtfhdz.substring(0, gfhtfhdz.indexOf("地"));
                }
                main.put("FIELD02", gfhtfhdz);
            }
            String classifyflag = this.dbTran.getFirstSQLFieldValue("SELECT FLAG FROM OCR_FENLEI WHERE MBDM='" + cerCode + "'");
            if ("1".equals(classifyflag) && BasicStringUtil.isNotNullString((String) main.get("FIELD01"))) {
                String gfhtfhzl = (String) main.get("FIELD01");
                String regEx = "_";
                String str1 = "";
                if (gfhtfhzl.contains("坐落于:"))
                    str1 = gfhtfhzl.substring(0, gfhtfhzl.indexOf(":"));
                if (gfhtfhzl.contains("条规定项目中的"))
                    str1 = gfhtfhzl.substring(0, gfhtfhzl.indexOf("幢") - 2);
                if (gfhtfhzl.contains("坐落于") && !gfhtfhzl.contains("坐落于:"))
                    str1 = gfhtfhzl.substring(0, gfhtfhzl.indexOf("于"));
                if (BasicStringUtil.isNotNullString(gfhtfhzl)) {
                    gfhtfhzl = gfhtfhzl.substring(str1.length(), gfhtfhzl.length());
                    gfhtfhzl = gfhtfhzl.replaceAll(regEx, "");
                    if (gfhtfhzl.contains("地块"))
                        gfhtfhzl = gfhtfhzl.substring(0, gfhtfhzl.indexOf("地"));
                }
                main.put("FIELD01", gfhtfhzl);
            }
            System.out.println("数据--->>>> :" + dataList);
            if (this.dbTran.beginTran()) {
                String checkSql = "SELECT DATA FROM OCR_RECOGNIZE_DATA WHERE USER_CODE='" + userCode + "' AND RELATION_ID='" + relationId + "' AND TMPFIELD01='" + tmpfield01 + "'";
                String sql = null;
                String dataStr = this.dbTran.getFirstSQLFieldValue(checkSql);
                if (BasicStringUtil.isNullString(dataStr)) {
                    dataStr = JSONObject.fromObject(main).toString();
                    System.out.println("初次插入-->>>> :" + dataStr);
                    sql = "INSERT INTO OCR_RECOGNIZE_DATA (USER_CODE, RELATION_ID, TMPFIELD01, AJ_CODE, DATA) values('" + userCode + "', '" + relationId + "', '" + tmpfield01 + "', '" + ajCode + "', '" + dataStr + "')";
                } else {
                    System.out.println("之前的数据-->>>> :" + dataStr);
                    JSONObject mainData = JSONObject.fromObject(dataStr);
                    System.out.println(mainData);
                    System.out.println("--------------------1");
                    System.out.println(main);
                    System.out.println("--------------------2");
                    for (Iterator localIterator = main.keySet().iterator(); localIterator.hasNext(); ) {
                        Object key = localIterator.next();
                        if (mainData.containsKey(key)) {
                            System.out.println(mainData.get(key).getClass().getName());
                            System.out.println("-------------------");
                            mainData.put(key, String.valueOf(String.valueOf(mainData.get(key))) + String.valueOf(main.get(key)));
                            continue;
                        }
                        mainData.put(key, main.get(key));
                    }
                    dataStr = mainData.toString();
                    sql = "UPDATE OCR_RECOGNIZE_DATA SET DATA='" + dataStr + "' WHERE USER_CODE='" + userCode + "' AND RELATION_ID ='" + relationId + "' AND TMPFIELD01='" + tmpfield01 + "'";
                }
                if (!this.dbTran.ExecuteUpdateOnlyoneSQL(sql)) {
                    this.dbTran.rollbackTran();
                    return getResponse(false, "插入更新OCR主数据失败!\n" + sql, null);
                }
                String dd = JSONArray.fromObject(dataList).toString();
                sql = "INSERT INTO OCR_RECOGNIZE_DATA_DETAILS (USER_CODE, RELATION_ID, TMPFIELD01, FILE_NAME, DATA) values('" + userCode + "', '" + relationId + "', '" + tmpfield01 + "', '" + FILE_NAME + "', '" + dd + "')";
                if (!this.dbTran.ExecuteUpdateOnlyoneSQL(sql)) {
                    this.dbTran.rollbackTran();
                    return getResponse(false, "插入OCR子数据失败!\n" + sql, null);
                }
                this.dbTran.commitTran();
            }
            Map<Object, Object> res = new HashMap<>();
            res.put("FILE_NAME", FILE_NAME);
            res.put("data", dataList);
            res.put("rotate_angle", json.get("rotate_angle"));
            return getResponse(true, "识别成功！", res);
        }
        return getResponse(false, "该页面上没有可提取的数据！", null);
    }

    @ResponseBody
    @RequestMapping(value = {"/queryData"}, produces = {"application/json;charset=UTF-8"})
    public String queryData(HttpServletRequest request) {
        String userCode = request.getParameter("CZGYZH");
        String mbdm = request.getParameter("MBDM");
        String tmpfield01 = request.getParameter("LSLSH");
        String BUSINESS_CODE = request.getParameter("YWLXDM");
        this.logger.info("【" + userCode + "__" + mbdm + "__" + tmpfield01 + "__" + BUSINESS_CODE + "】准备获取数据---");
        Map<Object, Object> res = new HashMap<>();
        if (BasicStringUtil.isNotNullString(BUSINESS_CODE, userCode, mbdm, tmpfield01)) {
            StringBuilder sb = new StringBuilder();
            sb.append("SELECT A.CODE FROM BASIC_DOC_INFO A ");
            sb.append(" JOIN BASIC_DOC_BUSINESS B ON A.ID = B.DOC_ID ");
            sb.append(" WHERE B.BUSINESS_CODE = '" + BUSINESS_CODE + "'");
            String docCode = DBExecuteMgr.getFirstSQLFieldValue(sb.toString());
            if (BasicStringUtil.isNullString(docCode)) {
                res.put("flag", Boolean.valueOf(false));
                res.put("message", "匹配该业务类型代码 businessCode=" + BUSINESS_CODE + " 的文档类型未找到！");
                return JSONObject.fromObject(res).toString();
            }
            String relation_id = "(SELECT ID FROM DOCTYPE_LICENSE_RELATION  WHERE DOC_CODE='" + docCode + "' AND LICENSE_CODE='" + mbdm + "' )";
            String selSql = "SELECT DATA FROM OCR_RECOGNIZE_DATA WHERE DATA IS NOT NULL AND USER_CODE='" + userCode + "' AND RELATION_ID=" + relation_id + " AND TMPFIELD01='" + tmpfield01 + "'";
            String datas = DBExecuteMgr.getFirstSQLFieldValue(selSql);
            this.logger.info("【" + userCode + "__" + mbdm + "__" + tmpfield01 + "__" + BUSINESS_CODE + "】查询SQL：" + selSql);
            this.logger.info("【" + userCode + "__" + mbdm + "__" + tmpfield01 + "__" + BUSINESS_CODE + "】查询结果：" + datas);
            if (BasicStringUtil.isNullString(datas)) {
                res.put("flag", Boolean.valueOf(false));
                res.put("message", "根据参数信息没有查到ocr识别结果！");
                return JSONObject.fromObject(res).toString();
            }
            JSONObject jSONObject = JSONObject.fromObject(datas);
            if (jSONObject.size() > 0 && jSONObject != null) {
                String toNumberSql = "SELECT FIELDNUMBER FROM OCR_ZIDIAN WHERE LICENSE_CODE='" + mbdm + "'";
                Map temp1Map = DBExecuteMgr.ExecuteSelectAllSQL(toNumberSql);
                String regEx = "[年月日]";
                String fieldNumber = null;
                if (temp1Map.size() > 0 && temp1Map != null) {
                    Map tempMap = null;
                    for (int j = 1; j < temp1Map.size(); j++) {
                        tempMap = (Map) temp1Map.get(String.valueOf(j));
                        System.out.println("tempMap:====" + tempMap);
                        fieldNumber = (String) jSONObject.get(tempMap.get("FIELDNUMBER"));
                        if (BasicStringUtil.isNullString(fieldNumber))
                            fieldNumber = "1";
                        if (!ToNumber.isStartWithNumber(fieldNumber) && (fieldNumber.contains("元") || fieldNumber.contains("圆"))) {
                            if (fieldNumber.contains("圆")) {
                                String regExnew = "[圆]";
                                fieldNumber = fieldNumber.replaceAll(regExnew, "元");
                            }
                            fieldNumber = ToNumber.ChineseConvertToNumber(fieldNumber);
                        }
                        if (fieldNumber.contains("年") && fieldNumber.contains("月")) {
                            if (fieldNumber.contains("日")) {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy年M月d日");
                                try {
                                    Date d = sdf.parse(fieldNumber);
                                    sdf = new SimpleDateFormat("yyyy年MM月dd日");
                                    System.out.println(sdf.format(d));
                                    fieldNumber = sdf.format(d);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }
                            fieldNumber = fieldNumber.replaceAll(regEx, "");
                            if (BasicStringUtil.isNotNullString(fieldNumber) && fieldNumber.length() == 5) {
                                sb = new StringBuilder(fieldNumber);
                                sb.insert(4, "0");
                                fieldNumber = sb.toString();
                            }
                        }
                        String DATE_REGEX = "^([1-9]\\d{3}-)(([0]{0,1}[1-9]-)|([1][0-2]-))(([0-3]{0,1}[0-9]))$";
                        boolean matches = Pattern.matches(DATE_REGEX, fieldNumber);
                        if (matches) {
                            String regExnew = "[-]";
                            fieldNumber = fieldNumber.replaceAll(regExnew, "");
                        }
                        if (("FIELD05".equals(tempMap.get("FIELDNUMBER")) || ("FIELD06".equals(tempMap.get("FIELDNUMBER")) && "JCZM".equals(mbdm))) && (fieldNumber.contains(".") || fieldNumber.contains("%")))
                            if (fieldNumber.contains(".")) {
                                fieldNumber = fieldNumber.substring(0, fieldNumber.indexOf("."));
                            } else {
                                fieldNumber = fieldNumber.substring(0, fieldNumber.indexOf("%"));
                            }
                        if (("FIELD23".equals(tempMap.get("FIELDNUMBER")) || ("FIELD24".equals(tempMap.get("FIELDNUMBER")) && "DWKHDJB".equals(mbdm))) && (fieldNumber.contains(".") || fieldNumber.contains("%")))
                            if (fieldNumber.contains(".")) {
                                fieldNumber = fieldNumber.substring(0, fieldNumber.indexOf("."));
                            } else {
                                fieldNumber = fieldNumber.substring(0, fieldNumber.indexOf("%"));
                            }
                        jSONObject.put(tempMap.get("FIELDNUMBER"), fieldNumber);
                        System.out.println("更新后" + j + "次：" + datas);
                    }
                }
                res.put("message", "获取结果成功！");
            }
            datas = JSONObject.fromObject(jSONObject).toString();
            datas = "[" + datas.replaceAll("\r\n", ",") + "]";
            res.put("data", JSONArray.fromObject(datas));
            res.put("flag", Boolean.valueOf(true));
            this.logger.info("【" + userCode + "__" + mbdm + "__" + tmpfield01 + "__" + BUSINESS_CODE + "】返回值：" + JSONObject.fromObject(res).toString());
        } else {
            res.put("flag", Boolean.valueOf(false));
            res.put("message", "请带上完整参数重试！");
        }
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping(value = {"/showLastOcrData"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String showLastOcrData(HttpServletRequest request) {
        String userCode = request.getParameter("USER_CODE");
        if (this.dbTran.isNotExistsData("SELECT * FROM USERS WHERE NAME='" + userCode + "'"))
            return getResponse(false, "用户账号【" + userCode + "】不存在！", null);
        String sql1 = "SELECT AJ_CODE FROM OCR_RECOGNIZE_DATA A WHERE A.USER_CODE = '" + userCode + "' ORDER BY A.CREATE_TIME DESC ";
        String ajCodesStr = this.dbTran.getSelectSQLFieldManyValue(sql1, "AJ_CODE");
        List<String> ajCodes = new ArrayList();
        String[] a = ajCodesStr.split("\\r\\n");
        byte b;
        int i;
        String[] arrayOfString1;
        for (i = (arrayOfString1 = a).length, b = 0; b < i; ) {
            String ajCode = arrayOfString1[b];
            if (!ajCodes.contains(a))
                ajCodes.add(ajCode);
            if (ajCodes.size() >= 5)
                break;
            b++;
        }
        String inAj = ajCodes.toString().replace(", ", "','").replace("[", "('").replace("]", "')");
        System.out.println(String.valueOf(userCode) + "最近的5笔案卷" + inAj);
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT A.USER_CODE, A.RELATION_ID, A.CATEGORY, A.AJ_CODE, A.TMPFIELD01, B.JNXX_NO, B.DESCS, C.NAME, C.FIELDS ");
        sb.append("FROM OCR_RECOGNIZE_DATA A ");
        sb.append("JOIN DOCTYPE_LICENSE_RELATION B ON A.RELATION_ID=B.ID ");
        sb.append("JOIN LICENSE_INFO C ON B.LICENSE_CODE = C.CODE ");
        sb.append("WHERE A.USER_CODE = '" + userCode + "' ");
        sb.append("AND A.AJ_CODE IN " + inAj + " ");
        sb.append("ORDER BY A.CREATE_TIME DESC ");
        String sql = sb.toString();
        System.out.println(sql);
        List<Map> list = this.dbTran.ExecuteSelectAllSQL2List(sql);
        for (Map<String, List> map : list) {
            sql = "SELECT DATA, FILE_NAME, PAGE_NO FROM OCR_RECOGNIZE_DATA_DETAILS WHERE USER_CODE='" + userCode + "' AND RELATION_ID ='" + map.get("RELATION_ID") + "' AND TMPFIELD01='" + map.get("TMPFIELD01") + "' ORDER BY CREATE_TIME";
            map.put("children_data", this.dbTran.ExecuteSelectAllSQL2List(sql));
            System.out.println("查找明细 : " + sql);
        }
        return getResponse(true, "处理成功！", list);
    }

    @RequestMapping(value = {"/updateAllData"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String updateAllData(HttpServletRequest request) {
        String userCode = request.getParameter("USER_CODE");
        String relationId = request.getParameter("RELATION_ID");
        String tmpfield01 = request.getParameter("TMPFIELD01");
        String fieldsData = request.getParameter("FIELDS_DATA");
        if (BasicStringUtil.isNull4String(userCode, relationId, tmpfield01, fieldsData))
            return getResponse(false, "参数缺失", null);
        String sql = "UPDATE OCR_RECOGNIZE_DATA SET DATA='" + fieldsData + "' WHERE USER_CODE='" + userCode + "' AND RELATION_ID ='" + relationId + "' AND TMPFIELD01='" + tmpfield01 + "'";
        if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(sql))
            return getResponse(true, "执行成功", null);
        return getResponse(false, "处理失败！" + sql, null);
    }

    @RequestMapping(value = {"/updateSingleData"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String updateSingleData(HttpServletRequest request) {
        String userCode = request.getParameter("USER_CODE");
        String relationId = request.getParameter("RELATION_ID");
        String tmpfield01 = request.getParameter("TMPFIELD01");
        String fileName = request.getParameter("FILE_NAME");
        String fieldsData = request.getParameter("FIELDS_DATA");
        if (BasicStringUtil.isNull4String(userCode, relationId, tmpfield01, fileName))
            return getResponse(false, "参数缺失", null);
        String sql = "UPDATE OCR_RECOGNIZE_DATA_DETAILS SET DATA='" + fieldsData + "' WHERE USER_CODE='" + userCode + "' AND RELATION_ID ='" + relationId + "' AND TMPFIELD01='" + tmpfield01 + "' AND FILE_NAME='" + fileName + "'";
        if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(sql))
            return getResponse(true, "执行成功", null);
        return getResponse(false, "处理失败！" + sql, null);
    }

    @RequestMapping(value = {"/updateSinglePageNo"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String updateSinglePageNo(HttpServletRequest request) {
        String userCode = request.getParameter("USER_CODE");
        String relationId = request.getParameter("RELATION_ID");
        String tmpfield01 = request.getParameter("TMPFIELD01");
        String PAGE_NO = request.getParameter("PAGE_NO");
        String fileName = request.getParameter("FILE_NAME");
        if (BasicStringUtil.isNull4String(userCode, relationId, tmpfield01, fileName))
            return getResponse(false, "参数缺失", null);
        String sql = "UPDATE OCR_RECOGNIZE_DATA_DETAILS SET PAGE_NO='" + PAGE_NO + "' WHERE USER_CODE='" + userCode + "' AND RELATION_ID ='" + relationId + "' AND TMPFIELD01='" + tmpfield01 + "' AND FILE_NAME='" + fileName + "'";
        if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(sql))
            return getResponse(true, "执行成功", null);
        return getResponse(false, "处理失败！" + sql, null);
    }
}
