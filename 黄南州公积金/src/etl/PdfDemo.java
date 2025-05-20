package etl;

import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;

import java.io.File;
import java.util.Map;

public class PdfDemo implements EtlCustomRunInterface {

    private final Logger logger = Logger.getLogger(PdfDemo.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        Map<String, String> ywdataMap = null;

        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(tranMgr, DataArchivingEtl09.class.getName());
        String selectAllSql = "select distinct dang_hao from c_pdf";
        String dangHao = "";
        if (dbFileUtil.loadDbData(selectAllSql)) {
            while (dbFileUtil.hasNext()) {
                if (etlField != null) {
                    if (etlField.IsStopRunFlag()) {
                        logger.info("档案同步ETL...手动停止!");
                        break;
                    }

                }

                ywdataMap = dbFileUtil.next();

                String pdf = makePdfFile(ywdataMap, "szlc", "E:\\桌面\\深圳历程\\" + ywdataMap.get("DANG_HAO") + ".pdf");
                System.out.println("pdf = " + pdf);
            }
        }
        return 0;
    }

    public String makePdfFile(Map printMap, String modeCode, String filePath) {
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(modeCode);
        File outFile = new File(filePath);
        if (tmpField.writePdfTemplateFile(outFile, printMap))
            return filePath;
        return "";
    }
}
