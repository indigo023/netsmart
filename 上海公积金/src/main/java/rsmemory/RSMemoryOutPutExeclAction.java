package rsmemory;

import basic.*;
import database.databaseLogMgr;
import httpvardefine.ApplicationDefine;
import httpvardefine.MiniuiReturnJson;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.hssf.util.Region;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.util.Map;
import java.util.TreeMap;

public class RSMemoryOutPutExeclAction extends Action {
    private static int _$1 = 1000;

    static final int _$2 = 10;

    static final float _$3 = 25.0F;

    static final Logger _$4;

    static {
        _$1 = RSMemoryFinalData.printmemoryRow;
        _$4 = Logger.getLogger("rsmemory.RSMemoryOutPutExeclAction");
    }

    public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception {
        System.out.println("-------------RSMemoryOutPutExeclAction1");
        StringBuffer stringBuffer = new StringBuffer();
        RSMemoryMgr rSMemoryMgr = null;
        HttpSession httpSession = request.getSession();
        String str1 = request.getParameter("rsmemoryname");
        String str2, str3 = RSMemoryMgrOperatorFunction.getUserName(str2 = (String) request.getSession().getAttribute("SessionUserCode"));
        String str4 = request.getParameter("beginpage");
        String str5 = request.getParameter("pageIndex");
        String str6 = request.getParameter("pageSize");
        if (BasicStringUtil.isNullString(str2)) {
            RequestDefine.setRequestErrMsg(request, "本用户没有登录系统！");
            if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                return super.execute(mapping, form, request, response);
            return mapping.findForward("failure");
        }
        if (BasicStringUtil.isNullString(str1)) {
            if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                return super.execute(mapping, form, request, response);
            return mapping.findForward("failure");
        }
        if ((rSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(httpSession, str1)) == null) {
            if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                return super.execute(mapping, form, request, response);
            return mapping.findForward("failure");
        }
        if (rSMemoryMgr.getTotalPage() < 1) {
            RequestDefine.setRequestErrMsg(request, "没有可以生成EXCEL文件的查询数据！");
            if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                return super.execute(mapping, form, request, response);
            return mapping.findForward("failure");
        }
        if (_$1(rSMemoryMgr, request, response))
            return super.execute(mapping, form, request, response);
        if (!rSMemoryMgr.GlobalLcokRSMemory(true)) {
            databaseLogMgr.errorLog("rsmemory.RSMemoryOutPutExeclAction", "GlobalLcokRSMemory", String.valueOf(str1) + "-" + rSMemoryMgr.loginUserCode + "锁定本次数据操作失败,数据操作还未处理完成请等待...");
            request.setAttribute("RequestErrorMessage", "数据操作还未完成请等待...");
            request.setAttribute("rsmemoryname", str1);
            if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                return super.execute(mapping, form, request, response);
            return mapping.findForward("failure");
        }
        try {
            File file = ApplicationDefine.getRootTempFile(request, ".xls");
            int i = 0;
            int j = 0;
            if (BasicStringUtil.isNotNullString(str5, str6)) {
                i = BasicNumberUtil.getNumber(str5) - 1;
                j = BasicNumberUtil.getNumber(str6);
            }
            System.out.println("-------------RSMemoryOutPutExeclAction" + str1);
            if (_$1(rSMemoryMgr, file, i, j)) {
                System.out.println("-------------outPutExcelFile" + str1);
//                paramHttpServletRequest.setAttribute("RequestShowFileName", "temp/" + file.getName());
                System.out.println("file.getAbsolutePath() = " + file.getAbsolutePath());

                try {
                    FileInputStream fis = new FileInputStream(file.getAbsolutePath());
                    OutputStream os = response.getOutputStream();

                    // 获取文件长度
                    long fileLength = fis.getChannel().size();

                    // 设置响应头
                    response.setContentType("application/octet-stream");
                    response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
                    response.setHeader("Content-Length", String.valueOf(fileLength));

                    // 读取文件并写入响应输出流
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    // 刷新输出流
                    os.flush();
                } catch (IOException e) {
                    System.err.println("导出excle文件异常: " + e.getMessage());
                    e.printStackTrace();
                    // 处理异常，例如记录日志或返回错误信息
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                }
                return null;
//                return mapping.findForward("success");

                /*if (MiniuiReturnJson.miniuiReturnFile(paramHttpServletRequest, paramHttpServletResponse, "temp/" + file.getName()))
                    return super.execute(paramActionMapping, paramActionForm, paramHttpServletRequest, paramHttpServletResponse);
                return paramActionMapping.findForward("success");*/
            }
            String str;
            if (BasicStringUtil.isNotNullString(str = rSMemoryMgr.getMessage())) {
                RequestDefine.setRequestErrMsg(request, "生成EXCEL文件失败！(请选用指定项Excel导出)[" + str + "]");
                _$4.error("RSMemoryOutPutExeclAction strUserCode:" + str2);
                _$4.error("RSMemoryOutPutExeclAction:" + str1);
                if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
                    return super.execute(mapping, form, request, response);
                return mapping.findForward("failure");
            }
        } catch (Exception exception2) {
            Exception exception1;
            (exception1 = null).printStackTrace();
        } finally {
            if (rSMemoryMgr != null && !rSMemoryMgr.GlobalLcokRSMemory(false))
                databaseLogMgr.errorLog("rsmemory.RSMemoryOutPutExeclAction", "GlobalLcokRSMemory", String.valueOf(str1) + "解锁本次数据操作失败,数据操作还未处理完成请等待...");
        }
        RequestDefine.setRequestErrMsg(request, "生成EXCEL文件失败！");
        if (MiniuiReturnJson.miniuiReturnErrorJson(request, response))
            return super.execute(mapping, form, request, response);
        return mapping.findForward("failure");
    }

    private boolean _$1(RSMemoryMgr paramRSMemoryMgr, File paramFile, int paramInt1, int paramInt2) {
        String str1;
        if (BasicNumberUtil.getNumber(str1 = BasicStringUtil.isNull(str1 = systemConfigMgr.getConfigString("RSMemoryOutPutExeclActionTimeout"), "180")) < 180)
            str1 = "180";
        String str2 = null;
        Object object1 = null;
        String str3 = null;
        RSField rSField = null;
        TreeMap treeMap = new TreeMap();
        Map map1 = null;
        Map map2 = null;
        String str4 = null;
        Object object2 = null;
        Object object3 = null;
        Object object4 = null;
        Object object5 = null;
        Object object6 = null;
        Object object7 = null;
        String str5 = null;
        String str6 = null;
        char c = 'Ĥ';
        boolean bool1 = false;
        byte b = 0;
        Map map3 = null;
        BasicRunTimeUtil basicRunTimeUtil;
        (basicRunTimeUtil = new BasicRunTimeUtil("rsmemory.RSMemoryOutPutExeclAction.outPutExcelFile")).beginRun();
        if (paramRSMemoryMgr.getTotalPage() > 0)
            if (paramInt1 >= 0 && paramInt2 > 0) {
                map3 = paramRSMemoryMgr.getAllPrintMap(paramInt1, paramInt2);
            } else {
                map3 = paramRSMemoryMgr.getAllPrintMap(false);
                paramInt1 = 0;
            }
        HSSFRow hSSFRow = null;
        HSSFCell hSSFCell = null;
        HSSFWorkbook hSSFWorkbook;
        HSSFCellStyle hSSFCellStyle1;
        (hSSFCellStyle1 = (hSSFWorkbook = new HSSFWorkbook()).createCellStyle()).setAlignment((short) 3);
        str2 = ExcelUtil.getSheetName(paramRSMemoryMgr.getRSMemoryShowName());
        HSSFSheet hSSFSheet;
        (hSSFSheet = hSSFWorkbook.createSheet(str2)).createFreezePane(1, 2);
        hSSFWorkbook.setSheetName(0, str2, (short) 1);
        hSSFSheet.setMargin((short) 0, 0.3D);
        hSSFSheet.setMargin((short) 1, 0.3D);
        HSSFHeader hSSFHeader;
        (hSSFHeader = hSSFSheet.getHeader()).setLeft("SEAMS SYSTEM PRINT");
        HSSFFooter hSSFFooter;
        (hSSFFooter = hSSFSheet.getFooter()).setRight("Print Time:" + HSSFFooter.time());
        hSSFFooter.setCenter("PageNo:" + HSSFFooter.page() + "/" + HSSFFooter.numPages());
        HSSFCellStyle hSSFCellStyle2 = null;
        HSSFCellStyle hSSFCellStyle3;
        (hSSFCellStyle3 = hSSFWorkbook.createCellStyle()).setFillPattern((short) 1);
        hSSFCellStyle3.setFillForegroundColor((short) 52);
        hSSFCellStyle3.setBorderBottom((short) 1);
        hSSFCellStyle3.setBorderLeft((short) 1);
        hSSFCellStyle3.setBorderRight((short) 1);
        hSSFCellStyle3.setBorderTop((short) 1);
        hSSFCellStyle3.setVerticalAlignment((short) 1);
        HSSFCellStyle hSSFCellStyle4;
        (hSSFCellStyle4 = hSSFWorkbook.createCellStyle()).setFillPattern((short) 1);
        hSSFCellStyle4.setFillForegroundColor((short) 41);
        hSSFCellStyle4.setBorderBottom((short) 1);
        hSSFCellStyle4.setBorderLeft((short) 1);
        hSSFCellStyle4.setBorderRight((short) 1);
        hSSFCellStyle4.setBorderTop((short) 1);
        hSSFCellStyle4.setVerticalAlignment((short) 1);
        HSSFCellStyle hSSFCellStyle5;
        (hSSFCellStyle5 = hSSFWorkbook.createCellStyle()).setFillPattern((short) 1);
        hSSFCellStyle5.setFillForegroundColor((short) 43);
        hSSFCellStyle5.setBorderBottom((short) 1);
        hSSFCellStyle5.setBorderLeft((short) 1);
        hSSFCellStyle5.setBorderRight((short) 1);
        hSSFCellStyle5.setBorderTop((short) 1);
        hSSFCellStyle5.setVerticalAlignment((short) 1);
        HSSFDataFormat hSSFDataFormat = hSSFWorkbook.createDataFormat();
        HSSFCellStyle hSSFCellStyle6;
        (hSSFCellStyle6 = hSSFWorkbook.createCellStyle()).setAlignment((short) 3);
        hSSFCellStyle6.setBorderBottom((short) 1);
        hSSFCellStyle6.setBorderLeft((short) 1);
        hSSFCellStyle6.setBorderRight((short) 1);
        hSSFCellStyle6.setBorderTop((short) 1);
        hSSFCellStyle6.setDataFormat(hSSFDataFormat.getFormat("0.00"));
        hSSFCellStyle6.setVerticalAlignment((short) 1);
        HSSFCellStyle hSSFCellStyle7;
        (hSSFCellStyle7 = hSSFWorkbook.createCellStyle()).setAlignment((short) 2);
        hSSFCellStyle7.setVerticalAlignment((short) 1);
        hSSFSheet.getPrintSetup();
        hSSFSheet.getPrintSetup().setPaperSize((short) 9);
        hSSFSheet.setGridsPrinted(true);
        hSSFSheet.setHorizontallyCenter(true);
        int i, j = (i = paramInt1 + 1) + ((map3 == null) ? 0 : map3.size()) - 1;
        boolean bool2 = false;
        if (map3 != null) {
            (hSSFRow = hSSFSheet.createRow(1)).setHeightInPoints(25.0F);
            if (paramRSMemoryMgr.isPrintNumber) {
                (hSSFCell = hSSFRow.createCell((short) b)).setEncoding((short) 1);
                hSSFCell.getCellStyle().setWrapText(true);
                hSSFCell.setCellStyle(hSSFCellStyle3);
                hSSFCell.setCellValue("序号");
                _$1(treeMap, b, "序号");
                b++;
            }
            for (byte b1 = 0; b1 < paramRSMemoryMgr.getVcRSField().size(); b1++) {
                if (!(rSField = (RSField) paramRSMemoryMgr.getVcRSField().get(b1)).fieldIsHref) {
                    if (!rSField.fieldIsExcelCell)
                        if (!rSField.fieldPrintShow)
                            continue;
                    (hSSFCell = hSSFRow.createCell((short) b)).setEncoding((short) 1);
                    hSSFCell.setCellStyle(hSSFCellStyle3);
                    hSSFCell.setCellValue(rSField.fieldShowName);
                    _$1(treeMap, b, rSField.fieldShowName);
                    b++;
                }
                continue;
            }
            (hSSFRow = hSSFSheet.createRow(0)).setHeightInPoints(25.0F);
            Region region = new Region(0, (short) 0, 0, (short) (b - 1));
            hSSFSheet.addMergedRegion(region);
            (hSSFCell = hSSFRow.createCell((short) 0)).setEncoding((short) 1);
            hSSFCell.setCellStyle(hSSFCellStyle7);
            hSSFCell.setCellValue(paramRSMemoryMgr.getRSMemoryShowName());
            paramRSMemoryMgr.initRSFieldMap();
            for (int k = i; k < j; k++) {
                map2 = (Map) map3.get(String.valueOf(k));
                if (k % 2 == 0) {
                    hSSFCellStyle2 = hSSFCellStyle4;
                } else {
                    hSSFCellStyle2 = hSSFCellStyle5;
                }
                if (map2 != null) {
                    paramRSMemoryMgr.initMapValueMap(map2);
                    (hSSFRow = hSSFSheet.createRow(k - paramInt1 + 1)).setHeightInPoints(25.0F);
                    b = 0;
                    if (paramRSMemoryMgr.isPrintNumber) {
                        (hSSFCell = hSSFRow.createCell((short) b)).setCellStyle(hSSFCellStyle2);
                        hSSFCell.setEncoding((short) 1);
                        hSSFCell.setCellType(0);
                        hSSFCell.setCellValue((String) map2.get("rownumber"));
                        b++;
                    }
                    for (byte b3 = 0; b3 < paramRSMemoryMgr.getVcRSField().size(); b3++) {
                        if (!(rSField = (RSField) paramRSMemoryMgr.getVcRSField().get(b3)).fieldIsHref)
                            if (rSField.fieldIsExcelCell) {
                                (hSSFCell = hSSFRow.createCell((short) b)).setCellStyle(hSSFCellStyle1);
                                str3 = rSField.getFieldExcelCellFormula();
                                hSSFCell.setCellFormula(ExcelUtil.parseCellFormula(str3, b + 1, k + 2));
                                b++;
                            } else if (rSField.fieldPrintShow) {
                                str4 = rSField.fieldDbName;
                                map1 = rSField.fieldMap;
                                (hSSFCell = hSSFRow.createCell((short) b)).setCellStyle(hSSFCellStyle2);
                                if (!rSField.fieldType.equalsIgnoreCase("NUMBER")) {
                                    hSSFCell.setEncoding((short) 1);
                                    hSSFCell.setCellType(1);
                                    hSSFCell.getCellStyle().setWrapText(true);
                                } else {
                                    hSSFCell.setCellType(0);
                                }
                                if (map1 != null) {
                                    if (BasicStringUtil.isNullString(str6 = (String) map2.get(str4))) {
                                        str5 = "";
                                    } else {
                                        str5 = (String) map1.get(str6);
                                    }
                                    _$1(treeMap, b, str5);
                                    if (str6 == null && BasicStringUtil.isNullString(str5)) {
                                        hSSFCell.setCellValue("");
                                    } else if (str6 != null && BasicStringUtil.isNullString(str5)) {
                                        hSSFCell.setEncoding((short) 1);
                                        hSSFCell.setCellValue(str6);
                                    } else {
                                        hSSFCell.setEncoding((short) 1);
                                        hSSFCell.setCellValue(str5);
                                    }
                                } else {
                                    if (BasicStringUtil.isNotNullString(rSField.fieldManyMakeString)) {
                                        str6 = BasicParamString.getParseString(rSField.fieldManyMakeString, paramRSMemoryMgr.mapValueMap, map2);
                                    } else {
                                        str6 = (String) map2.get(str4);
                                    }
                                    str6 = rSField.getRsfieldExcelShowFormat(str6, map2, true);
                                    _$1(treeMap, b, str6);
                                    if (BasicStringUtil.isNullString(str6)) {
                                        hSSFCell.setCellValue("");
                                    } else if (rSField.fieldType.equalsIgnoreCase("NUMBER")) {
                                        if (BasicNumberUtil.isMoneyString(str6)) {
                                            hSSFCell.setCellValue(BasicNumberUtil.getDouble(str6));
                                        } else {
                                            hSSFCell.setEncoding((short) 1);
                                            hSSFCell.setCellValue(BasicUtil.br2cr(str6));
                                        }
                                    } else {
                                        hSSFCell.setCellValue(BasicUtil.br2cr(str6));
                                    }
                                }
                                b++;
                            }
                    }
                    if (basicRunTimeUtil.getElapsedRunSecond() > BasicNumberUtil.getNumber(str1)) {
                        paramRSMemoryMgr.releaseRSFieldMap();
                        paramRSMemoryMgr.actionMessage("你生成的报表太大，请重新查询数据。");
                        return false;
                    }
                }
            }
            if (paramRSMemoryMgr.getHaveTotalRow()) {
                (hSSFRow = hSSFSheet.createRow(j - paramInt1 + 1)).setHeightInPoints(25.0F);
                hSSFCell = hSSFRow.createCell((short) 0);
                if (j % 2 == 0) {
                    hSSFCellStyle2 = hSSFCellStyle4;
                } else {
                    hSSFCellStyle2 = hSSFCellStyle5;
                }
                hSSFCell.setCellStyle(hSSFCellStyle2);
                hSSFCell.setEncoding((short) 1);
                hSSFCell.setCellValue("合计");
            }
            b = 0;
            if (paramRSMemoryMgr.isPrintNumber) {
                int m;
                if ((m = _$1(treeMap, b)) <= 4) {
                    hSSFSheet.setColumnWidth((short) b, (short) (c * m * 2));
                } else {
                    hSSFSheet.setColumnWidth((short) b, (short) (c * m));
                }
                b++;
            }
            for (byte b2 = 0; b2 < paramRSMemoryMgr.getVcRSField().size(); b2++) {
                if (!(rSField = (RSField) paramRSMemoryMgr.getVcRSField().get(b2)).fieldIsHref)
                    if (rSField.fieldPrintShow) {
                        int m;
                        if ((m = _$1(treeMap, b)) <= 4) {
                            hSSFSheet.setColumnWidth((short) b, (short) (c * m * 2));
                        } else if (c * m > 65535) {
                            hSSFSheet.setColumnWidth((short) b, (short) -1);
                        } else {
                            hSSFSheet.setColumnWidth((short) b, (short) (c * m));
                        }
                        if (paramRSMemoryMgr.getHaveTotalRow()) {
                            if (b > 0)
                                (hSSFCell = hSSFRow.createCell((short) b)).setCellStyle(hSSFCellStyle2);
                            if (paramRSMemoryMgr.getHaveTotalRow())
                                if (rSField.fieldIsTotal && rSField.fieldType.equalsIgnoreCase("NUMBER")) {
                                    hSSFCell.setCellFormula(ExcelUtil.makeCloumnCellSumFormula(b + 1, 3, j - paramInt1 + 1));
                                } else if (rSField.fieldType.equalsIgnoreCase("NUMBER") && !BasicStringUtil.isNullString(rSField.fieldExcelCellFormula)) {
                                    hSSFCell.setCellFormula(ExcelUtil.parseCellFormula(rSField.fieldExcelCellFormula, b + 1, j - paramInt1 + 2));
                                }
                        }
                        b++;
                    }
            }
            paramRSMemoryMgr.releaseRSFieldMap();
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(paramFile);
            hSSFWorkbook.write(fileOutputStream);
            fileOutputStream.close();
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private void _$1(Map paramMap, int paramInt, String paramString) {
        String str = null;
        int i = 0;
        int j = 0;
        if (BasicStringUtil.isNullString(paramString)) {
            j = 1;
        } else {
            j = (paramString.getBytes()).length;
        }
        if (paramMap != null) {
            if (BasicStringUtil.isNullString(str = (String) paramMap.get(String.valueOf(paramInt)))) {
                i = 0;
            } else {
                i = BasicNumberUtil.getNumber(str);
            }
            if (j > i)
                paramMap.put(String.valueOf(paramInt), String.valueOf(j));
        }
    }

    private int _$1(Map paramMap, int paramInt) {
        String str = null;
        int i = 1;
        if (paramMap != null)
            if (!BasicStringUtil.isNullString(str = (String) paramMap.get(String.valueOf(paramInt))))
                i = BasicNumberUtil.getNumber(str);
        return i;
    }

    private boolean _$1(RSMemoryMgr paramRSMemoryMgr, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) {
        boolean bool = false;
        String str1 = paramHttpServletRequest.getParameter("beginpage");
        String str2 = paramHttpServletRequest.getParameter("pageIndex");
        String str3 = paramHttpServletRequest.getParameter("pageSize");
        try {
            if (BasicStringUtil.isNullString(str2, str3) && (paramRSMemoryMgr.getTotalCount() > _$1 || BasicStringUtil.isNotNullString(str1))) {
                paramHttpServletResponse.setCharacterEncoding("utf-8");
                Map map;
                if ((map = BasicStringUtil.getParseMapString(paramHttpServletRequest.getQueryString(), "&", "=")) != null) {
                    map.remove("beginpage");
                    map.put("_t", BasicStringUtil.getRandomTimeString(4));
                }
                PrintWriter printWriter = paramHttpServletResponse.getWriter();
                int i = BasicNumberUtil.getNumber(str1);
                int j = 0;
                if (BasicStringUtil.isNullString(str1)) {
                    i = BasicNumberUtil.getDivSplitPage(j = (paramRSMemoryMgr.getCurrentPageNumber() - 1) * paramRSMemoryMgr.getShowQueryRowofPage() + 1, _$1 * 10) - 1;
                } else {
                    j = (paramRSMemoryMgr.getCurrentPageNumber() - 1) * paramRSMemoryMgr.getShowQueryRowofPage() + 1;
                }
                int k = BasicNumberUtil.getDivSplitPage(paramRSMemoryMgr.getTotalCount(), _$1);
                int m = i * _$1;
                printWriter.write(String.valueOf(paramRSMemoryMgr.getDispHeadName()) + "(分页EXCEL打印)：<br>");
                for (int n = i * 10; n < k && n < (i + 1) * 10; n++) {
                    String str4 = "";
                    String str5 = "";
                    int i1 = (n + 1) * _$1;
                    String str6 = "(" + (n * _$1 + 1) + "-" + ((i1 > paramRSMemoryMgr.getTotalCount()) ? paramRSMemoryMgr.getTotalCount() : i1) + ")";
                    if (j >= n * _$1 + 1 && j < (n + 1) * _$1 + 1) {
                        str5 = "&gt;";
                        str4 = "&lt;";
                    }
                    printWriter.write("<a href='./RSMemoryOutPutExeclAction.do?pageIndex=" + (n * _$1 + 1) + "&pageSize=" + _$1 + "&" + BasicMapUtil.urlEncode(map) + "' title=\"" + str6 + "\" target='_blank'>" + str4 + "第" + (n + 1) + "页" + str5 + "</a>&nbsp;&nbsp;");
                }
                printWriter.write("<br>");
                if (i > 0)
                    printWriter.write("<a href='./RSMemoryOutPutExeclAction.do?beginpage=" + (i - 1) + "&" + BasicMapUtil.urlEncode(map) + "'>【上一页】</a>&nbsp;&nbsp;");
                if (k > (i + 1) * 10)
                    printWriter.write("<a href='./RSMemoryOutPutExeclAction.do?beginpage=" + (i + 1) + "&" + BasicMapUtil.urlEncode(map) + "'>【下一页】</a>");
                bool = true;
            }
        } catch (Exception exception) {
            bool = false;
        }
        return bool;
    }
}
