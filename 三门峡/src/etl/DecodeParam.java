package etl;

import basic.BasicStringUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DecodeParam {

    public static void main(String[] args) {
        String  jsonStr = null;
        try {
            jsonStr = URLDecoder.decode("%5B%7B%22SLID%22:%22201804020049%20%20%20%20%20%20%20%20%22,%22SFCF%22:%22%E6%97%A0%E6%9F%A5%E5%B0%81%22" +
                    ",%22SFYY%22:%22%E6%97%A0%E5%BC%82%E8%AE%AE%22,%22QLRXXLIST%22:%22%20ZJHM=37112119891225001X%22,%22BDCDJZMH%22:%22%E9%B2%81%EF%BC%8" +
                    "82018%EF%BC%89%E9%BD%90%E6%B2%B3%E5%8E%BF%E4%B8%8D%E5%8A%A8%E4%BA%A7%E6%9D%83%E7%AC%AC0002231%E5%8F%B7%22,%22YYXXOBJECT%22:%22%22," +
                    "%22SFYG%22:%22%E6%97%A0%E9%A2%84%E5%91%8A%22,%22CDSJ%22:%222023-03-17%2017:37:21%22,%22BDCDYH%22:%22371425100029GB00179F00121131%2" +
                    "2,%22FWYT%22:%22%E4%BD%8F%E5%AE%85%22,%22SFDY%22:%22%E5%B7%B2%E6%8A%B5%E6%8A%BC%22,%22SCJZMJ%22:%22109.16%22,%22FWXZ%22:%22%E5%B8%" +
                    "82%E5%9C%BA%E5%8C%96%E5%95%86%E5%93%81%E6%88%BF%22,%22JGSJ%22:%222016-06-30%22,%22DYAQLIST%22:%22%7BZGZQSE=,%20DYFS=1,%20DYQLR=%E4" +
                    "%B8%AD%E5%9B%BD%E5%86%9C%E4%B8%9A%E9%93%B6%E8%A1%8C%E8%82%A1%E4%BB%BD%E6%9C%89%E9%99%90%E5%85%AC%E5%8F%B8%E9%BD%90%E6%B2%B3%E5%8E%" +
                    "BF%E6%94%AF%E8%A1%8C,%20QLQX=2015-05-11%E8%B5%B72040-05-11%E6%AD%A2,%20BDBZQSE=34,%20DYAQDJSJ=2018-04-12%2008:57:37,%20DYLB=0,%20D" +
                    "JZMH=%E9%B2%81%EF%BC%882018%EF%BC%89%E9%BD%90%E6%B2%B3%E5%8E%BF%E4%B8%8D%E5%8A%A8%E4%BA%A7%E8%AF%81%E6%98%8E%E7%AC%AC0003154%E5%8F" +
                    "%B7%7D%22,%22ZCS%22:%2226%22,%22SFYD%22:%22%E6%97%A0%E9%A2%84%E6%8A%B5%22,%22ZL%22:%22%E5%8F%8B%E8%B0%8A%E8%B7%AF66%E5%8F%B7%E9%87" +
                    "%91%E9%93%AD%E9%B2%8D%E7%A6%A7%E7%8E%B0%E4%BB%A3%E5%9F%8E12%E5%8F%B7%E6%A5%BC1%E5%8D%95%E5%85%831301%E5%AE%A4%22,%22DJSJ%22:%22201" +
                    "8-04-12%2000:00:00%22,%22BDCQZH%22:%22%E9%B2%81%EF%BC%882018%EF%BC%89%E9%BD%90%E6%B2%B3%E5%8E%BF%E4%B8%8D%E5%8A%A8%E4%BA%A7%E6%9D%" +
                    "83%E7%AC%AC0002231%E5%8F%B7%22,%22CFXXLIST%22:%22%22,%22MYC%22:%2213%22,%22SYQX%22:%222011/03/09%E8%87%B32081/03/09%22,%22QTLIST%2" +
                    "2:%22%7BZMQLHSX=,%20FJ=1-106%E5%8F%B7%E5%82%A8%E8%97%8F%E5%AE%A4%E5%BB%BA%E7%AD%91%E9%9D%A2%E7%A7%AF7.6%E5%B9%B3%E6%96%B9%E7%B1%B3" +
                    "*rn**rn*%E5%85%A8%E9%83%A8%E6%8A%B5%E6%8A%BC%EF%BC%8C%E6%8A%B5%E6%8A%BC%E9%9D%A2%E7%A7%AF%EF%BC%9A109.16%E5%B9%B3%E6%96%B9%E7%B1%B" +
                    "3%EF%BC%8C%E5%B1%A5%E8%A1%8C%E5%80%BA%E5%8A%A1%E6%9C%9F%E9%99%90:2015-05-11%E8%B5%B72040-05-11%E6%AD%A2%E3%80%82,%20YWR=,%20QLQTDJ" +
                    "=%E5%85%B1%E7%94%A8%E5%AE%97%E5%9C%B0%E9%9D%A2%E7%A7%AF%EF%BC%9A69795%E3%8E%A1*rn*%E6%88%BF%E5%B1%8B%E7%BB%93%E6%9E%84%EF%BC%9A%E9" +
                    "%92%A2%E7%AD%8B%E6%B7%B7%E5%87%9D%E5%9C%9F%E7%BB%93%E6%9E%84*rn*%E6%88%BF%E5%B1%8B%E5%BB%BA%E7%AD%91%E9%9D%A2%E7%A7%AF%EF%BC%9A84." +
                    "6%E3%8E%A1*ca*%20%E5%88%86%E6%91%8A%E5%BB%BA%E7%AD%91%E9%9D%A2%E7%A7%AF%EF%BC%9A24.56%E3%8E%A1%7D%22,%22GYQK%22:%22%E5%8D%95%E7%8B" +
                    "%AC%E6%89%80%E6%9C%89%22,%22BDCLX%22:%22%E5%9C%9F%E5%9C%B0%E5%92%8C%E6%88%BF%E5%B1%8B%22,%22FWJG%22:%22%E9%92%A2%E7%AD%8B%E6%B7%B7" +
                    "%E5%87%9D%E5%9C%9F%E7%BB%93%E6%9E%84%22,%22_id%22:18,%22_uid%22:18%7D%5D,", "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        System.out.println("jsonStr");
        System.out.println(jsonStr);
        JSONArray jsonArr = JSONArray.fromObject(jsonStr);
        List jsonList = JSONArray.toList(jsonArr);
        String qlqtzd = null;
        for (int i = 0; i < jsonList.size(); i++) {
            JSONObject reqJsonCell = JSONObject.fromObject(jsonList.get(i));
             qlqtzd = reqJsonCell.getString("QTLIST");
            System.out.println("11111111111111");

            System.out.println(qlqtzd);

        }
       // Map qlqtzdMap= mapStringToMap(qlqtzd);
        //System.out.println(qlqtzdMap);



        System.out.println(qlqtzd.indexOf("QLQTDJ=")+7);
        //String shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf("YWR="));

        System.out.println(qlqtzd.indexOf(",",qlqtzd.indexOf("QLQTDJ=")+7)+2);

        String shitQTStr = null;
        try {
            shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf(",",qlqtzd.indexOf("QLQTDJ=")+7)+2);

        } catch (Exception e) {

        }

        if (BasicStringUtil.isNullString(shitQTStr)){
            shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf("}",qlqtzd.indexOf("QLQTDJ=")+7));
        }
        shitQTStr=shitQTStr.replace("*rn*", "\n").replace("*ca*", "\n")
                .replace("？", "平方米").replace("?", "平方米");
        System.out.println(shitQTStr);
//
//
//        String encode="%20";
//        String decode=encode;
//        try {
//            //encode=URLEncoder.encode("我水水水水你好","UTF-8");
//            decode= URLDecoder.decode(decode,"UTF-8");
//
//        } catch (UnsupportedEncodingException e) {
//            e.printStackTrace();
//        }
//        System.out.println(encode);
//        System.out.println(decode);
    }

     static Map<String, String> mapStringToMap(String str) {
        str = str.substring(1, str.length() - 1);
        String[] strs = str.split(",");
        Map<String, String> map = new HashMap<String, String>();
        for (String string : strs) {
            String key = string.split("=")[0];
            String value = string.split("=")[1];
            map.put(key, value);
        }
        return map;
    }

}
