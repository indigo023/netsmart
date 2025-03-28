package wt.dzgjj.util;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;

import java.util.Map;

public class GetPositionUtilEtl implements EtlCustomRunInterface {
    public int etlRun(EtlField field) {
        Map descMap = BasicStringUtil.getParseMapString(field.etlRunDesc);
        String code = (String) descMap.get("file_type_code");
        String itemOrder = (String) descMap.get("item_order");
        String relationDesc = (String) descMap.get("relation_name");
        System.out.println("需要查询的数据为file_type_code--" + code);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(code);
        System.out.println("--1-------" + tmpField);
        System.out.println("--2-------" + tmpField.getSignPosFieldByCode("WZ"));
        int leftBottomX = tmpField.getSignPosFieldByCode("WZ").getLeftBottomX();
        int leftBottomY = tmpField.getSignPosFieldByCode("WZ").getLeftBottomY();
        int rightTopX = tmpField.getSignPosFieldByCode("WZ").getRightTopX();
        int rightTopY = tmpField.getSignPosFieldByCode("WZ").getRightTopY();
        System.out.println("leftBottomX:" + leftBottomX);
        System.out.println("leftBottomY:" + leftBottomY);
        System.out.println("rightTopX:" + rightTopX);
        System.out.println("rightTopY:" + rightTopY);
        System.out.println("填写的位置为：Sign_Left=" + leftBottomX + ";Sign_Bottom=" + leftBottomY + ";Sign_Right=" + rightTopX + ";Sign_Top=" + rightTopY + ";Pdfpage=1");
        if (BasicStringUtil.isNotNullString(code, itemOrder, relationDesc)) {
            String position = "Sign_Left=" + leftBottomX + ";Sign_Bottom=" + leftBottomY + ";Sign_Right=" + rightTopX + ";Sign_Top=" + rightTopY + ";Pdfpage=1";
            String imageHw = "IMAGE_WIDTH=2;IMAGE_HEIGHT=1";
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            boolean retFlag = false;
            if (dbTran.beginTran()) {
                String delSql01 = "delete from COMBINE_PERSON_POSITION_YJ WHERE FILE_TYPE_CODE ='" + code + "' AND ITEM_ORDER ='" + itemOrder + "'";
                String delSql02 = "delete from COMBINE_RELATION_POSITION_YJ WHERE FILE_TYPE_CODE ='" + code + "' AND ITEM_ORDER ='" + itemOrder + "'";
                dbTran.ExecuteUpdateSQL(delSql01);
                dbTran.ExecuteUpdateSQL(delSql02);
                String insetSql01 = "INSERT INTO COMBINE_PERSON_POSITION_YJ (ITEM_ORDER,SIGN_POSITION,FILE_TYPE_CODE,IMAGE_HEIGHT_WIDTH,NEXT_WIDTH,PAGE_NUMBER) VALUES (" + itemOrder + ",'" + position + "','" + code + "','" + imageHw + "',1,1)";
                String insetSql02 = "INSERT INTO COMBINE_RELATION_POSITION_YJ (ITEM_ORDER,RELATION_NAME,RELATION_DESC,FILE_TYPE_CODE) VALUES (" + itemOrder + ",'0" + itemOrder + "','" + relationDesc + "','" + code + "')";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insetSql01)) {
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insetSql02)) {
                        System.out.println("记录成功了！");
                        retFlag = true;
                    } else {
                        System.out.println("位置添加失败了02，COMBINE_RELATION_POSITION_YJ_sql:" + insetSql02);
                    }
                } else {
                    System.out.println("位置添加失败了01，COMBINE_PERSON_POSITION_YJ_sql:" + insetSql01);
                }
                if (retFlag) {
                    dbTran.commitTran();
                } else {
                    dbTran.roolbackTran();
                }
            }
        } else {
            System.out.println("传值出现空值：file_type_code：" + code + ";item_order:" + itemOrder + ";relation_name:" + relationDesc);
        }
        return 1;
    }
}
