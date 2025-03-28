import java.io.File;

public class toUpLow {
    public static void main(String[] args) {
        String a = "select field01, field02, field03, field04, field05, field06, field07, field08, field09, field10, field11, field12, field13, field14, field15, field16, field17, field18, field19, field20, field21, field22, businesscode, pdf_type from jczm ";
        a = "insert into jczm\n" +
                "  (field01, field02, field03, field04, field05, field06, field07, field08, field09, field10, field11, field12, field13, field14, field15, field16, field17, field18, field19, field20, field21, field22, businesscode, pdf_type)\n" +
                "values\n" +
                "  ('{:field01}', '{:field02}', '{:field03}', '{:field04}', '{:field05}', '{:field06}', '{:field07}', '{:field08}', '{:field09}', '{:field10}', '{:field11}', '{:field12}', '{:field13}', '{:field14}', '{:field15}', '{:field16}', '{:field17}', '{:field18}', '{:field19}', '{:field20}', '{:field21}', '{:field22}', '{:businesscode}', '{:pdf_type}');\n";

        a = "update jczm set field02 = '{:field02}',field03 = '{:field03}', field04 = '{:field04}',field05 = '{:field05}',field06 = '{:field06}',field07 = '{:field07}',field08 = '{:field08}',field09 = '{:field09}',field10 = '{:field10}',field11 = '{:field11}',field12 = '{:field12}',field13 = '{:field13}',field14 = '{:field14}',field15 = '{:field15}',field16 = '{:field16}',field17 = '{:field17}',field18 = '{:field18}',field19 = '{:field19}',field20 = '{:field20}',field21 = '{:field21}',field22 = '{:field22}',businesscode = '{:businesscode}',pdf_type = '{:pdf_type}' where field01 = '{:field01}'";
        a = "&mode=scan&business_code=ln006&aj_branch=00031011&aj_scanbranch=00031011&user=wt_gpy&flow_code=0&aj_name=胡伟亚&aj_date=20211102&time=1635839917582&field01=-4537397&field02=20211102&field03=ln006&field04=13048119831206136X&field05=2010101031071&field06=310077008642&field07=胡伟亚&field10=身份证&callback_url=";
        a = a.toUpperCase();

        System.out.println(a);


        String ywlxdm="ZY-GJ--26-";
        String[] magic = ywlxdm.split("-", -1);

        for (String b :magic){
            System.out.println("b:"+b);
        }
        String YJMLDM = magic[0];
        String EJMLDM = magic[1];
        String WTDM = magic[2];
        String XH = magic[3];
        String BH = magic[4];

        String batchPath = "" ;

        try {
            //temp
            File folder = new File(batchPath);
            long freeSpace = folder.getFreeSpace();
            double freeSpaceGB = (double) freeSpace / (1024 * 1024 * 1024);
            System.out.println("系统temp临时存储剩余空间：" + freeSpaceGB + " GB");




        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();

        }

        double aa=181.5457000732422;
        System.out.println(aa<10);
    }
}
