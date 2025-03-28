import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;

public class test {
    public static void main(String[] args) {
        /*tring b= null;
        System.out.println(String.valueOf(b));
        Map map= new HashMap<>();
        map.put("1",null);
        String a;
        a= String.valueOf(map.get("1"));
        System.out.println(a);*/
//
//        String money = " ";
//        System.out.println(isEmpty(money));
//        if (BasicStringUtil.isNotNullString(money)&&!" ".equals(money)) {
//            if (money.indexOf(",") > -1)
//                money = money.replace(",", "");
//            money = number2CNMontrayUnit(new BigDecimal(money));
//        }
//        System.out.println(money);
//        Map paramMap=new HashMap();
//        paramMap.put("jinke".toUpperCase(), money);
//        System.out.println(paramMap);



        try {
            System.out.println(URLDecoder.decode("BDSJ:%7B%22falsereason%22:%22%E7%BC%B41%E6%9C%88%E5%85%AC%E7%A7%AF%E9%87%91%22,%22factpayamt%22:%2264689.00%22,%22paymode%22:%22%E8%BD%AC%E8%B4%A6%22,%22op%22:%22%E9%97%B5%E7%BA%A2%E7%87%95%22,%22acbankname%22:%22%E7%BA%A2%E6%B2%B3%E5%93%88%E5%B0%BC%E6%97%8F%E5%BD%9D%E6%97%8F%E8%87%AA%E6%B2%BB%E5%B7%9E%E4%BD%8F%E6%88%BF%E5%85%AC%E7%A7%AF%E9%87%91%E7%AE%A1%E7%90%86%E4%B8%AD%E5%BF%83%22,%22hostsernum%22:%223051%22,%22unitaccnum%22:%22532527000178%22,%22acbankno%22:%2253001666353059111111%22,%22payvounum%22:%22%22,%22date%22:%222023-03-03%22,%22unitpreaccnum%22:%22%22,%22unitaccname%22:%22%E4%BA%91%E5%8D%97%E7%9C%81%E5%9C%B0%E8%B4%A8%E7%9F%BF%E4%BA%A7%E5%8B%98%E6%9F%A5%E5%BC%80%E5%8F%91%E5%B1%80%E7%AC%AC%E4%B8%80%E6%B0%B4%E6%96%87%E5%9C%B0%E8%B4%A8%E5%B7%A5%E7%A8%8B%E5%9C%B0%E8%B4%A8%E5%A4%A7%E9%98%9F%E6%B3%B8%E8%A5%BF%E5%9F%BA%E5%9C%B0%22,%22regnum%22:%222023030300003051%22,%22payinaccbank%22:%22%E8%B4%A2%E5%8A%A1%E7%A7%91%E5%BB%BA%E8%A1%8C%22,%22instcode%22:%22%E6%B3%B8%E8%A5%BF%E7%AE%A1%E7%90%86%E9%83%A8%22,%22YWBLJGDM%22:%2208730007%22,%22CZGYZH%22:%220702%22,%22AJTM%22:%22%E9%97%B5%E7%BA%A2%E7%87%95%22,%22personData%22:%5B%22%E9%92%9F%E5%A9%B7%E5%AA%9B~532527197209200041~01%22%5D%7D","UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }


    }

    public static boolean isEmpty(String strings){

        for (int i = 0;i<strings.length();i++) {

            String  str= String.valueOf(strings.charAt(i));

                if(" ".equals(str))
                    return true;
        }

        return false;
    }


    public static String number2CNMontrayUnit(BigDecimal numberOfMoney) {
        StringBuffer sb = new StringBuffer();
        int signum = numberOfMoney.signum();
        if (signum == 0)
            return "零元整";
        long number = numberOfMoney.movePointRight(2).setScale(0, 4).abs().longValue();
        long scale = number % 100L;
        int numUnit = 0;
        int numIndex = 0;
        boolean getZero = false;
        if (scale <= 0L) {
            numIndex = 2;
            number /= 100L;
            getZero = true;
        }
        if (scale > 0L && scale % 10L <= 0L) {
            numIndex = 1;
            number /= 10L;
            getZero = true;
        }
        int zeroSize = 0;
        while (number > 0L) {
            numUnit = (int)(number % 10L);
            if (numUnit > 0) {
                if (numIndex == 9 && zeroSize >= 3)
                    sb.insert(0, CN_UPPER_MONETRAY_UNIT[6]);
                if (numIndex == 13 && zeroSize >= 3)
                    sb.insert(0, CN_UPPER_MONETRAY_UNIT[10]);
                sb.insert(0, CN_UPPER_MONETRAY_UNIT[numIndex]);
                sb.insert(0, CN_UPPER_NUMBER[numUnit]);
                getZero = false;
                zeroSize = 0;
            } else {
                zeroSize++;
                if (!getZero)
                    sb.insert(0, CN_UPPER_NUMBER[numUnit]);
                if (numIndex == 2) {
                    if (number > 0L)
                        sb.insert(0, CN_UPPER_MONETRAY_UNIT[numIndex]);
                } else if ((numIndex - 2) % 4 == 0 && number % 1000L > 0L) {
                    sb.insert(0, CN_UPPER_MONETRAY_UNIT[numIndex]);
                }
                getZero = true;
            }
            number /= 10L;
            numIndex++;
        }
        if (signum == -1)
            sb.insert(0, "负");
        if (scale <= 0L)
            sb.append("整");
        return sb.toString();
    }

    private static final String[] CN_UPPER_MONETRAY_UNIT = new String[] {
            "分", "角", "元", "拾", "佰", "仟", "万", "拾", "佰", "仟",
            "亿", "拾", "佰", "仟", "兆", "拾", "佰", "仟" };

    private static final String CN_FULL = "整";

    private static final String CN_NEGATIVE = "负";

    private static final int MONEY_PRECISION = 2;

    private static final String CN_ZEOR_FULL = "零元整";

    private static final String[] CN_UPPER_NUMBER = new String[] { "零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖" };
}
