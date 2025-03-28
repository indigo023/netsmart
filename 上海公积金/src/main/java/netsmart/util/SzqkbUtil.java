package netsmart.util;

import basic.BasicStringUtil;
import database.cnfConnection.cnfDBExecuteTranMgr;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.hssf.util.Region;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Map;

/**
 * 收支情况表
 *
 * @author Administrator
 *
 */
public class SzqkbUtil
{
    public static HSSFFont createCellFont(HSSFFont columnHeadFont, int fontSize, short weight)
    {
        columnHeadFont.setFontName("宋体");
        columnHeadFont.setFontHeightInPoints((short) fontSize);
        columnHeadFont.setBoldweight(weight);
        return columnHeadFont;
    }

    public static HSSFCellStyle createOutCellStyle(HSSFCellStyle columnHeadStyle, HSSFFont columnHeadFont, int align, int verAlign, int left, int right, int top, int bottom)
    {
        columnHeadStyle.setFont(columnHeadFont);
        columnHeadStyle.setAlignment((short) align);
        columnHeadStyle.setVerticalAlignment((short) verAlign);

        // columnHeadStyle.setLocked(true);
        columnHeadStyle.setWrapText(true);
        columnHeadStyle.setBorderLeft((short) left);
        columnHeadStyle.setBorderRight((short) right);
        columnHeadStyle.setBorderTop((short) top);
        columnHeadStyle.setBorderBottom((short) bottom);

        return columnHeadStyle;
    }

    @SuppressWarnings("deprecation")
    public static void createRow(HSSFSheet sheet, int rowNum, String hts, HSSFCellStyle columnStyle, short colFrom, short colTo, short height)
    {
        HSSFRow row = sheet.getRow(rowNum);

        if (row == null)
        {
            row = sheet.createRow(rowNum);
        }

        if (row.getCell(colFrom) == null)
        {
            for (int j = colFrom; j <= colTo; j++)
            {
                HSSFCell createCell = row.createCell((short) j);
                createCell.setCellStyle(columnStyle);
            }
        }

        row.setHeightInPoints(height);
        HSSFCell cell = row.getCell(colFrom);// 第三行第四列
        sheet.addMergedRegion(new Region(rowNum, colFrom, rowNum, colTo));
        cell.setCellValue(hts);
        cell.setCellStyle(columnStyle);
    }

    public static String getFormString(String money, String zero)
    {
        if (BasicStringUtil.isNotNullString(money))
        {
            if ("2".equalsIgnoreCase(zero))
            {
                return new DecimalFormat("###,###,###,##0.00").format(Double.valueOf(money));
            }
            else
            {
                return new DecimalFormat("###,###,###,##0").format(Double.valueOf(money));
            }
        }
        else if ("2".equalsIgnoreCase(zero))
        {
            return "0.00";
        }
        else
        {
            return "0";
        }
    }

    @SuppressWarnings({ "deprecation" })
    public static boolean makeExcelFile(cnfDBExecuteTranMgr cnfDbExe, String filePath, String modelFilePath, String year, String month, String vName)
    {
        FileInputStream localFileInputStream = null;
        FileOutputStream localFileOutputStream = null;

        HSSFWorkbook workBook = null;
        try
        {
            localFileInputStream = new FileInputStream(filePath);
            localFileOutputStream = new FileOutputStream(modelFilePath);

            workBook = new HSSFWorkbook(localFileInputStream);
        }
        catch (IOException e)
        {
            System.out.println("生成模板文件失败！");
            return false;
        }

        String nowDate = year + month;

        HSSFSheet sheet = null;
        try
        {
            sheet = workBook.getSheetAt(0);

            HSSFFont font9 = workBook.createFont();// 9号字
            font9 = createCellFont(font9, 8, HSSFFont.BOLDWEIGHT_NORMAL);

            HSSFCellStyle columnHeadStyle1 = workBook.createCellStyle();// 9号字，居中
            // 第一个参数：样式，第二个参数：字体，第三个参数：对齐方式，第四个参数：左边框大小，第五个参数：右边框大小，第六个参数：上边框大小，第七个参数：下边框大小
            columnHeadStyle1 = createOutCellStyle(columnHeadStyle1, font9, HSSFCellStyle.ALIGN_CENTER, HSSFCellStyle.VERTICAL_CENTER, 1, 1, 1, 1);

            HSSFCellStyle columnHeadStyle1_ = workBook.createCellStyle();// 9号字，居右
            // 第一个参数：样式，第二个参数：字体，第三个参数：对齐方式，第四个参数：左边框大小，第五个参数：右边框大小，第六个参数：上边框大小，第七个参数：下边框大小
            columnHeadStyle1_ = createOutCellStyle(columnHeadStyle1_, font9, HSSFCellStyle.ALIGN_RIGHT, HSSFCellStyle.VERTICAL_CENTER, 1, 1, 1, 1);

            HSSFCellStyle columnHeadStyle3 = workBook.createCellStyle();// 9号字，居右
            // 第一个参数：样式，第二个参数：字体，第三个参数：对齐方式，第四个参数：左边框大小，第五个参数：右边框大小，第六个参数：上边框大小，第七个参数：下边框大小
            columnHeadStyle3 = createOutCellStyle(columnHeadStyle3, font9, HSSFCellStyle.ALIGN_LEFT, HSSFCellStyle.VERTICAL_CENTER, 0, 0, 0, 0);

            sheet.getRow(0).getCell((short) 0).setCellValue(year + "年" + month + "月份收支情况表");

            int rowNum = 6;
            int column = 12;

            Map dataMap = cnfDbExe.ExecuteSelectAllSQL("SELECT * FROM " + vName + " WHERE TJSJ='" + nowDate + "' ORDER BY ZJSXH");
            Map tmpMap = null;
            for (int i = 1; i < dataMap.size(); i++)
            {
                tmpMap = (Map) dataMap.get(String.valueOf(i));

                HSSFRow row = sheet.getRow(rowNum);
                if (row == null)
                {
                    row = sheet.createRow(rowNum);
                }

                if (row.getCell((short) 0) == null)
                {
                    for (int j = 0; j < column; j++)
                    {
                        if (j == 0)
                        {
                            HSSFCell createCell = row.createCell((short) j);
                            createCell.setCellStyle(columnHeadStyle1);
                        }
                        else
                        {
                            HSSFCell createCell = row.createCell((short) j);
                            createCell.setCellStyle(columnHeadStyle1_);
                        }
                    }
                }

                row.setHeightInPoints(20);

                sheet.getRow(rowNum).getCell((short) 0).setCellValue(cnfDbExe.getFirstSQLFieldValue("SELECT YHJC FROM V_CW_DH WHERE DHDM='" + tmpMap.get("ZHYH_BM") + "'"));// 银行
                sheet.getRow(rowNum).getCell((short) 1).setCellValue(getFormString((String) tmpMap.get("BQ_GJE"), "2"));// 当月归集额
                sheet.getRow(rowNum).getCell((short) 2).setCellValue(getFormString((String) tmpMap.get("BN_GJE"), "2"));// 当年累计归集额
                sheet.getRow(rowNum).getCell((short) 3).setCellValue(getFormString((String) tmpMap.get("BQ_ZQE"), "2"));// 当月支取额
                sheet.getRow(rowNum).getCell((short) 4).setCellValue(getFormString((String) tmpMap.get("BN_ZQE"), "2"));// 当年累计支取额
                sheet.getRow(rowNum).getCell((short) 5).setCellValue(getFormString((String) tmpMap.get("BQ_DKFFE"), "2"));// 当月贷款发放额
                sheet.getRow(rowNum).getCell((short) 6).setCellValue(getFormString((String) tmpMap.get("BN_DKFFE"), "2"));// 当年贷款发放额
                sheet.getRow(rowNum).getCell((short) 7).setCellValue(getFormString((String) tmpMap.get("BQ_HSBJ"), "2"));// 当月贷款回收本金
                sheet.getRow(rowNum).getCell((short) 8).setCellValue(getFormString((String) tmpMap.get("BQ_HSLX"), "2"));// 当月贷款回收利息
                sheet.getRow(rowNum).getCell((short) 9).setCellValue(getFormString((String) tmpMap.get("BN_HSJE"), "2"));// 本年累计贷款回收额
                sheet.getRow(rowNum).getCell((short) 10).setCellValue(getFormString((String) tmpMap.get("BQ_CKYE"), "2"));// 当月存款余额
                sheet.getRow(rowNum).getCell((short) 11).setCellValue(getFormString((String) tmpMap.get("BN_ZJJLR"), "2"));// 本年资金净流入

                rowNum = rowNum + 1;
            }

            HSSFRow row = sheet.getRow(rowNum);
            if (row == null)
            {
                row = sheet.createRow(rowNum);
            }

            if (row.getCell((short) 0) == null)
            {
                for (int j = 0; j < column; j++)
                {
                    if (j == 0)
                    {
                        HSSFCell createCell = row.createCell((short) j);
                        createCell.setCellStyle(columnHeadStyle1);
                    }
                    else
                    {
                        HSSFCell createCell = row.createCell((short) j);
                        createCell.setCellStyle(columnHeadStyle1_);
                    }
                }
            }

            Map fieldMap = cnfDbExe.getSelectSQLFieldMap(
                    "SELECT SUM(BQ_GJE) BQ_GJE,SUM(BN_GJE) BN_GJE,SUM(BQ_ZQE) BQ_ZQE,SUM(BN_ZQE) BN_ZQE,SUM(BQ_DKFFE) BQ_DKFFE,SUM(BN_DKFFE) BN_DKFFE,SUM(BQ_HSBJ) BQ_HSBJ,SUM(BQ_HSLX) BQ_HSLX,SUM(BN_HSJE) BN_HSJE,SUM(BQ_CKYE) BQ_CKYE,SUM(BN_ZJJLR) BN_ZJJLR FROM " + vName + " WHERE TJSJ='" + nowDate
                            + "'");

            sheet.getRow(rowNum).getCell((short) 0).setCellValue("合计");// 银行
            sheet.getRow(rowNum).getCell((short) 1).setCellValue(getFormString((String) fieldMap.get("BQ_GJE"), "2"));// 当月归集额
            sheet.getRow(rowNum).getCell((short) 2).setCellValue(getFormString((String) fieldMap.get("BN_GJE"), "2"));// 当年累计归集额
            sheet.getRow(rowNum).getCell((short) 3).setCellValue(getFormString((String) fieldMap.get("BQ_ZQE"), "2"));// 当月支取额
            sheet.getRow(rowNum).getCell((short) 4).setCellValue(getFormString((String) fieldMap.get("BN_ZQE"), "2"));// 当年累计支取额
            sheet.getRow(rowNum).getCell((short) 5).setCellValue(getFormString((String) fieldMap.get("BQ_DKFFE"), "2"));// 当月贷款发放额
            sheet.getRow(rowNum).getCell((short) 6).setCellValue(getFormString((String) fieldMap.get("BN_DKFFE"), "2"));// 当年贷款发放额
            sheet.getRow(rowNum).getCell((short) 7).setCellValue(getFormString((String) fieldMap.get("BQ_HSBJ"), "2"));// 当月贷款回收本金
            sheet.getRow(rowNum).getCell((short) 8).setCellValue(getFormString((String) fieldMap.get("BQ_HSLX"), "2"));// 当月贷款回收利息
            sheet.getRow(rowNum).getCell((short) 9).setCellValue(getFormString((String) fieldMap.get("BN_HSJE"), "2"));// 本年累计贷款回收额
            sheet.getRow(rowNum).getCell((short) 10).setCellValue(getFormString((String) fieldMap.get("BQ_CKYE"), "2"));// 当月存款余额
            sheet.getRow(rowNum).getCell((short) 11).setCellValue(getFormString((String) fieldMap.get("BN_ZJJLR"), "2"));// 本年资金净流入

            createRow(sheet, rowNum + 2, "制表单位：计财处", columnHeadStyle3, (short) 0, (short) 5, (short) 20);
            createRow(sheet, rowNum + 2, "制表人：", columnHeadStyle3, (short) 6, (short) 10, (short) 20);

            workBook.write(localFileOutputStream);

            localFileOutputStream.close();
            localFileOutputStream = null;

            localFileInputStream.close();
            localFileInputStream = null;

            sheet = null;
            workBook = null;

            return true;
        }
        catch (Exception e)
        {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

        finally
        {
            try
            {
                if (localFileInputStream != null)
                {
                    localFileInputStream.close();
                    localFileInputStream = null;
                }
                if (localFileOutputStream != null)
                {
                    localFileOutputStream.close();
                    localFileOutputStream = null;
                }

                sheet = null;
                workBook = null;
            }
            catch (Exception e)
            {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }

        return false;
    }
}