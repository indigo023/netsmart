package storeMgr.doccreate;

import basic.BasicStringUtil;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import storeMgr.docindex.jnxxdir.docYwxtJnxxLoadExcel;

import java.util.Vector;

public class docYwxtLoadExcelEtl implements EtlCustomRunInterface {
    public int etlRun(EtlField paramEtlField) {
        System.out.println(paramEtlField.etlRunDesc);
        if (BasicStringUtil.isNotNullString(paramEtlField.etlRunDesc)) {
            Vector vector = BasicStringUtil.getSplitStringVector(paramEtlField.etlRunDesc, ";");
            for (byte b = 0; b < vector.size(); b++) {
                docYwxtJnxxLoadExcel docYwxtJnxxLoadExcel;
                (docYwxtJnxxLoadExcel = new docYwxtJnxxLoadExcel()).loadExcelFile(String.valueOf(vector.get(b)));
            }
        }
        return 1;
    }
}
