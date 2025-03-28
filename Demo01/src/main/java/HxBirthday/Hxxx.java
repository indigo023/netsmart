package HxBirthday;

import java.util.ArrayList;
import java.util.List;

class Hxxx {
    private static String name="刘思维";
    private static String birthday="2000.02.21";
    private static String [] bir = birthday.split("\\.");
    private static int nian=Integer.valueOf(bir[0]);
    private static int yue=Integer.valueOf(bir[1]);
    private static int ri=Integer.valueOf(bir[2]);

    /**
     * 支持转换的最小农历年份
     */
    public static final int MIN_YEAR = 1991;

    /**
     * 支持转换的最大农历年份
     */
    public static final int MAX_YEAR = 2099;

    /**
     * 公历每月前的天数
     */
    private static final int[] DAYS_BEFORE_MONTH = {0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334, 365};
    /**
     * 用来表示1900年到2099年间农历年份的相关信息，共24位bit的16进制表示，其中：
     * 1. 前4位表示该年闰哪个月；
     * 2. 5-17位表示农历年份13个月的大小月分布，0表示小，1表示大；
     * 3. 最后7位表示农历年首（正月初一）对应的公历日期。
     * 以2014年的数据0x955ABF为例说明：
     * 1001 0101 0101 1010 1011 1111
     *  闰九月   农历正月初一对应公历1月31号
     */
    private static final int[] LUNAR_INFO = {
            /*1991-2000*/
            0x04974F, 0x064B44, 0x36A537, 0x0EA54A, 0x86B2BF, 0x05AC53, 0x0AB647, 0x5936BC, 0x092E50, 0x0C9645,
            /*2001-2010*/
            0x4D4AB8, 0x0D4A4C, 0x0DA541, 0x25AAB6, 0x056A49, 0x7AADBD, 0x025D52, 0x092D47, 0x5C95BA, 0x0A954E,
            /*2011-2020*/
            0x0B4A43, 0x4B5537, 0x0AD54A, 0x955ABF, 0x04BA53, 0x0A5B48, 0x652BBC, 0x052B50, 0x0A9345, 0x474AB9,
            /*2021-2030*/
            0x06AA4C, 0x0AD541, 0x24DAB6, 0x04B64A, 0x6a573D, 0x0A4E51, 0x0D2646, 0x5E933A, 0x0D534D, 0x05AA43,
            /*2031-2040*/
            0x36B537, 0x096D4B, 0xB4AEBF, 0x04AD53, 0x0A4D48, 0x6D25BC, 0x0D254F, 0x0D5244, 0x5DAA38, 0x0B5A4C,
            /*2041-2050*/
            0x056D41, 0x24ADB6, 0x049B4A, 0x7A4BBE, 0x0A4B51, 0x0AA546, 0x5B52BA, 0x06D24E, 0x0ADA42, 0x355B37,
            /*2051-2060*/
            0x09374B, 0x8497C1, 0x049753, 0x064B48, 0x66A53C, 0x0EA54F, 0x06AA44, 0x4AB638, 0x0AAE4C, 0x092E42,
            /*2061-2070*/
            0x3C9735, 0x0C9649, 0x7D4ABD, 0x0D4A51, 0x0DA545, 0x55AABA, 0x056A4E, 0x0A6D43, 0x452EB7, 0x052D4B,
            /*2071-2080*/
            0x8A95BF, 0x0A9553, 0x0B4A47, 0x6B553B, 0x0AD54F, 0x055A45, 0x4A5D38, 0x0A5B4C, 0x052B42, 0x3A93B6,
            /*2081-2090*/
            0x069349, 0x7729BD, 0x06AA51, 0x0AD546, 0x54DABA, 0x04B64E, 0x0A5743, 0x452738, 0x0D264A, 0x8E933E,
            /*2091-2099*/
            0x0D5252, 0x0DAA47, 0x66B53B, 0x056D4F, 0x04AE45, 0x4A4EB9, 0x0A4D4C, 0x0D1541, 0x2D92B5
    };

    /**
     * 传回农历 year年闰哪个月 1-12 , 没闰传回 0
     * @param year 将要计算的年份
     * @return 传回农历 year年闰哪个月1-12, 没闰传回 0
     */
    public static int leapMonth(int year) {
        return ((LUNAR_INFO[year - MIN_YEAR] & 0xF00000)) >> 20;
    }

    /**
     * 农历生日计算算法
     * @return 返回农历生日对应的公历生日
     */
    public static final String lunarToSolar() {

        int dayOffset;
        int leapMonth;
        int i;
        int j = -1;

        int[] solarInfo ;
        int yearsOff;
        String str = "";
        //该月是否是闰月(调用leapMonth()方法，先判断一下要查询的年份是否有闰月，并且闰的几月)
        boolean isLeapMonth;
        List<Integer> year = new ArrayList<>();
        for( i=nian;i<=2099;i++){
            year.add(i);
        }
        for (int years : year) {
            yearsOff = years;
            int lm = leapMonth(years);
            if(lm!=0){
                isLeapMonth = true;
            }else {
                isLeapMonth = false;
            }
            if (years < MIN_YEAR || years > MAX_YEAR ) {
                throw new IllegalArgumentException(
                        "Illegal lunar date, must be like that:\n\t" +
                                "year : 1900~2099\n\t" +
                                "month : 1~12\n\t" +
                                "day : 1~30");
            }
            dayOffset = (LUNAR_INFO[years - MIN_YEAR] & 0x001F) - 1;
            if (((LUNAR_INFO[years - MIN_YEAR] & 0x0060) >> 5) == 2) {
                dayOffset += 31;
            }
            for (i = 1; i < yue; i++) {//月份
                if ((LUNAR_INFO[years - MIN_YEAR] & (0x80000 >> (i - 1))) == 0) {
                    dayOffset += 29;
                } else {
                    dayOffset += 30;
                }
            }
            dayOffset += ri;//日期
            leapMonth = (LUNAR_INFO[years - MIN_YEAR] & 0xf00000) >> 20;
            // 这一年有闰月
            if (leapMonth != 0) {
                if (12 > leapMonth || (12 == leapMonth && isLeapMonth)) {
                    if ((LUNAR_INFO[years - MIN_YEAR] & (0x80000 >> (12 - 1))) == 0) {
                        dayOffset += 29;
                    } else {
                        dayOffset += 30;
                    }
                }
            }
            if (dayOffset > 366 || (years % 4 != 0 && dayOffset > 365)) {
                years += 1;
                if (years % 4 == 1) {
                    dayOffset -= 366;
                } else {
                    dayOffset -= 365;
                }
            }
            solarInfo = new int[3];
            for (i = 1; i < 13; i++) {
                int iPos = DAYS_BEFORE_MONTH[i];
                if (years % 4 == 0 && i > 2) {
                    iPos += 1;
                }
                if (years % 4 == 0 && i == 2 && iPos + 1 == dayOffset) {
                    solarInfo[1] = i;
                    solarInfo[2] = dayOffset - 31;
                    break;
                }
                if (iPos >= dayOffset) {
                    solarInfo[1] = i;
                    iPos = DAYS_BEFORE_MONTH[i - 1];
                    if (years % 4 == 0 && i > 2) {
                        iPos += 1;
                    }
                    if (dayOffset > iPos) {
                        solarInfo[2] = dayOffset - iPos;
                    } else if (dayOffset == iPos) {
                        if (years % 4 == 0 && i == 2) {
                            solarInfo[2] = DAYS_BEFORE_MONTH[i] - DAYS_BEFORE_MONTH[i - 1] + 1;
                        } else {
                            solarInfo[2] = DAYS_BEFORE_MONTH[i] - DAYS_BEFORE_MONTH[i - 1];
                        }
                    } else {
                        solarInfo[2] = dayOffset;
                    }
                    break;
                }
            }
            solarInfo[0] = years;
            for (i=0;i<solarInfo.length;i++){
                str = solarInfo[0]+"年"+solarInfo[1]+"月"+solarInfo[2]+"日";
            }
            j++;
            System.err.println(name+j+"岁公历生日为："+str);
        }
        return "o.O";
    }
    public static void main(String[] args) {
        //阴历转阳历
       System.err.println(lunarToSolar());

    }


//    /**
//     * 传回农历year年month月的总天数
//     *
//     * @param year   要计算的年份
//     * @param month        要计算的月
//     * @return 传回天数
//     */
//    final public static int daysInMonth(int year, int month) {
//        return daysInMonth(year, month, false);
//    }
//
//    /**
//     * 传回农历year年month月的总天数
//     *
//     * @param year   要计算的年份
//     * @param month    要计算的月
//     * @param leap   当月是否是闰月
//     * @return 传回天数，如果闰月是错误的，返回0.
//     */
//    public static final int daysInMonth(int year, int month, boolean leap) {
//        int leapMonth = leapMonth(year);
//        int offset = 0;
//        // 如果本年有闰月且month大于闰月时，需要校正
//        if (leapMonth != 0 && month > leapMonth) {
//            offset = 1;
//        }
//        // 不考虑闰月
//        if (!leap) {
//            return daysInLunarMonth(year, month + offset);
//        } else {
//            // 传入的闰月是正确的月份
//            if (leapMonth != 0 && leapMonth == month) {
//                return daysInLunarMonth(year, month + 1);
//            }
//        }
//        return 0;
//    }
//
//    /**
//     * 传回农历 year年的总天数
//     *
//     * @param year 将要计算的年份
//     * @return 返回传入年份的总天数
//     */
//    private static int daysInLunarYear(int year) {
//        int i, sum = 348;
//        if (leapMonth(year) != 0) {
//            sum = 377;
//        }
//        int monthInfo = LUNAR_INFO[year - MIN_YEAR] & 0x0FFF80;
//        for (i = 0x80000; i > 0x7; i >>= 1) {
//            if ((monthInfo & i) != 0) {
//                sum += 1;
//            }
//        }
//        return sum;
//    }
//
//    /**
//     * 传回农历 year年month月的总天数，总共有13个月包括闰月
//     *
//     * @param year  将要计算的年份
//     * @param month 将要计算的月份
//     * @return 传回农历 year年month月的总天数
//     */
//    private static int daysInLunarMonth(int year, int month) {
//        if ((LUNAR_INFO[year - MIN_YEAR] & (0x100000 >> month)) == 0) {
//            return 29;
//        } else {
//            return 30;
//        }
//    }
//





}
