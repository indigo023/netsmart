package netsmart.shanghai.enums;

/**
 * @Author ShengYun
 * @Create 2023-11-14 18:12
 * @Version 1.0
 * Description: 保管期限
 */
public enum ZhengJianLeiXingEnum {
    居民身份证("01A"),
    军官证("02B"),
    外国护照("03I"),
    中国护照("03J"),
    外国人永久居留身份证("04M"),
    台湾居民来往大陆通行证("06H"),
    边民出入境通行证("08"),
    临时居民身份证("09"),
    户口本("991"),
    解放军文职干部证("99C"),
    士兵证("99E"),
    武警文职干部证("99K"),
    武警士兵证("99L"),
    警官证("99D"),
    外交人员证件("13"),
    机动车驾驶证("14"),
    台湾居民居住证("994"),
    错误身份证("99X"),
    其他("99O");



    private final String code;

    ZhengJianLeiXingEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static String getZhengJianLeiXing(String code) {
        for (ZhengJianLeiXingEnum zhengJianLeiXing : ZhengJianLeiXingEnum.values()) {
            if (zhengJianLeiXing.getCode().equals(code)) {
                return zhengJianLeiXing.name();
            }
        }
        if ("05G1".equalsIgnoreCase(code)){
            return "港澳居民来往内地通行证（香港）";
        }
        if ("05G2".equalsIgnoreCase(code)){
            return "港澳居民来往内地通行证（澳门）";
        }
        if ("992".equalsIgnoreCase(code)){
            return "港澳居民居住证（香港）";
        }
        if ("993".equalsIgnoreCase(code)){
            return "港澳居民居住证（澳门）";
        }
        return "";
    }
}
