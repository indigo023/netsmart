package tangshan.etl;

import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

public class changeCharEtl implements EtlCustomRunInterface {
    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr mgr = new DBExecuteTranMgr();
        String selAjSql = "select aj_code,aj_name from loan_main_ajxx where  (aj_name LIKE '%a%' or aj_name LIKE '%b%' or aj_name LIKE '%c%' or aj_name LIKE '%d%' or aj_name LIKE '%e%' )AND  aj_type='3449' order by create_time ";
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(mgr, changeCharEtl.class.getName());
        Map<String, String> map = new HashMap();

        String ajcode;
        String ajname;
        if (dbFileUtil.loadDbData(selAjSql, 500)) {

            while (dbFileUtil.hasNext()) {
                map = dbFileUtil.next();
                ajcode = map.get("AJ_CODE");
                ajname = map.get("AJ_NAME");
                System.out.println(ajname);
                ajname = unsignedCharStringToByteArrayToString(ajname);
                System.out.println(ajname);
                mgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx set aj_name = '" + ajname + "' where aj_code='" + ajcode + "'");
            }
        }
        return 1;
    }


    /**
     * 将经过C语言中unsigned char类型转换后的字符串转换回来
     *
     * @param hexString unsigned char类型字符串
     * @return
     */
    public static String unsignedCharStringToByteArrayToString(String hexString) {
        byte[] bytes = new byte[hexString.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int index = i * 2;
            bytes[i] = (byte) ((Character.digit(hexString.charAt(index), 16) << 4)
                    + Character.digit(hexString.charAt(index + 1), 16));
        }
        return new String(bytes, Charset.forName("GBK"));
    }

}
