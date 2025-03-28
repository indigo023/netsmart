package hfgjj.webservice;

import systemconfig.systemConfigMgr;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

public class test {
    public static void main(String[] args) {
        String ywdata = "PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0idXRmLTgiPz48Zmx6bEdEPjxmaWVsZDAxPjUzNzIwMTgwOTA1ODU0PC9maWVsZDAxPjxwZXJzb24+PHNpZ25wZXJzb24+PHNmemg+MzQyNTAxMTk4OTA4MTkwNTM4PC9zZnpoPjx4aW5nbWluZz7kvZXmo648L3hpbmdtaW5nPjxzZmJtPjAxPC9zZmJtPjwvc2lnbnBlcnNvbj48L3BlcnNvbj48L2ZsemxHRD4=";

        ywdata=test.baseConvertStr(ywdata);
        System.out.println(ywdata);
        String linkUrl = systemConfigMgr.getConfigString("ImportConfig.serverIp");
        System.out.println(linkUrl);

    }

    public static String strConvertBase(String str) {
        if(null != str){
            Base64.Encoder encoder = Base64.getEncoder();
            return encoder.encodeToString(str.getBytes());
        }
        return null;
    }

    public static String baseConvertStr(String str) {
        if(null != str){
            Base64.Decoder decoder = Base64.getDecoder();
            try {
                return new String(decoder.decode(str.getBytes()), "GBK");
            } catch (UnsupportedEncodingException e) {
                return null;
            }
        }
        return null;
    }
}
