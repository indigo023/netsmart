import org.apache.commons.lang.StringUtils;

import java.text.DecimalFormat;

public class test {
    public static void main(String[] args) {
        String a ="21991249124BKJBJK123123_GJ0206";
        String b=StringUtils.substringBefore(a,"_");
        String c=StringUtils.substringAfter(a,"_");
        System.out.println(b);
        System.out.println(c);

        String aa="123.119";
        Double fromString = new Double(aa);
        System.out.println(fromString);
        double aaa=fromString;
        DecimalFormat dd = new DecimalFormat("0.00");
        String ee = dd.format(aaa);
        System.out.println(ee);

    }
}
