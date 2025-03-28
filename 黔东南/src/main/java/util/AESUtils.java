package util;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESUtils
{
  public String encrypt(String appkey, String str)
  {
    String result = "";
    try
    {
      String data = str;
      String key = appkey;
      String iv = appkey;
      Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
      int blockSize = cipher.getBlockSize();
      byte[] dataBytes = data.getBytes("utf-8");
      int plaintextLength = dataBytes.length;
      if (plaintextLength % blockSize != 0)
      {
        plaintextLength += blockSize - plaintextLength % blockSize;
      }
      byte[] plaintext = new byte[plaintextLength];
      System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);

      SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
      IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());
      cipher.init(1, keyspec, ivspec);
      byte[] encrypted = cipher.doFinal(plaintext);
      String encryptedStr = new BASE64Encoder().encode(encrypted);
      encryptedStr = encryptedStr.replaceAll("\n", "").replaceAll("\r", "");

      result = encryptedStr;
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }

    return result;
  }

  public String desCrypt(String key, String data)
  {
    try
    {
      String iv = key;
      byte[] encrypted1 = new BASE64Decoder().decodeBuffer(data);

      Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
      SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
      IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

      cipher.init(2, keyspec, ivspec);
      byte[] original = cipher.doFinal(encrypted1);
      String originalString = new String(original, "utf-8");
      String strAscii0 = asciiToString("0");
      return originalString.replaceAll(strAscii0, "");
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }return null;
  }

  public String asciiToString(String value)
  {
    StringBuffer sbu = new StringBuffer();
    String[] chars = value.split(",");
    for (int i = 0; i < chars.length; i++)
    {
      sbu.append((char)Integer.parseInt(chars[i]));
    }
    return sbu.toString();
  }

  public static void main(String[] args)
  {
    AESUtils utils = new AESUtils();
    String ywlsh="202408_8800005580400";
    String clbh="7777777";
//    String content = "&JKLX=query&YWBLJGDM=1301&YWCSJGDM=1301100003&YWLXDM=WTTQ01&BLQD=WX&YWLCDM=create&AJTM=%E5%BC%A0%E6%B5%B7%E6%B3%A2&YWRQ=2024723&TIME=1724395285124&YWLSH=202408_0000005580378&ZJHM=130424198308243121&DWZH=10008765&GRZH=10008765&JKHTBH=202408190001&time=1724395285124&CHARSET=UTF-8&SPQD=0";
      String content = "JKLX=scan&YWBLJGDM=1301&YWCSJGDM=1301100003&YWLXDM=WTTQ01&BLQD=WX&YWLCDM=create&AJTM=%E5%BC%A0%E6%B5%B7%E6%B3%A2&YWRQ=2024723&TIME=1724395285124&YWLSH="+ywlsh+"&" +
              "ZJHM=130424198308243121&DWZH=10008765&GRZH=10008765&JKHTBH=202408190001&time=1724395285124&CHARSET=UTF-8&SPQD=0&CLBH="+clbh;
//    String content = "&JKLX=scan&YWLXDM=WTKFS03&YWBLJGDM=1&YWCSJGDM=1&BLQD=wt&YWLCDM=0&AJTM=%E7%8E%8B%E5%85%83%E6%A0%B9&time=1567595497242&YWLSH=202410_1100006108994&ZJHM=52010219950223161X&YWRQ=20241020";
//    String content = "&JKLX=scan&CHARSET=UTF-8&YWBLJGDM=5226012001&YWCSJGDM=5226012001&ZJHM=52262319751016122X&DWZH=102000135&GRZH=102000135&AJTM=%E9%BE%99%E9%9D%96&TIME=1726652721888&time=1726652721888&YWLSH=202409_00000060842222&YWID=202409_0000006084097&YWRQ=20240918&YWLXDM=WTTQ01&BLQD=wx&YWLCDM=0&JKHTBH=null";
//    String content = "&YWLXDM=WTKFS03&YWLSH=202408_0000003380378";
    String content3 = "&YWLXDM=WTKFS03&YWLSH=202410_1100006108994&YWID=202410_1100006108994";
//    String content3 = "&YWLXDM=WTDH01&YWLSH=202410_0000006101608";
    String content4 = "&YWLSH=202410_10702357&YWID=202410_10702357&YWLXDM=WTDH04";

//    http://111.124.33.31:8008/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=GetCreateDataAction&vailduserlogin=false&encodeData=FkSdVaCKEqCEMjaOtyZMaY/Q4wmSVtiN496zgaHUzCS/N7Xks6vU4E1JsJRI609H9uWyuIt+YBRo0huLmC6rnNypZGwnLFuOIN+bGPxK32lIY+B6TRuCBiNj4fY9DjPGZ0Abg9TNG9ZRGjpqvZnttbaNEi4/RU5sqEFJq9vRlVAFgbd5Pzlkwf2lJhK8/76RF2R1lVMtCdP5BHUT/qZUwiis7ZuE1RC6eqSBBwCVGL6gy1KkEYkMf3puTi30a8SFyLOI9E4uVm7hZfhmrTdkYWpIHjCNh5mPyHCM7RPQZhOETyXNeNh9hPFA6CpCyeMgC9oRgfVBRvnqgcWyyj15gc+O91SVGNDfDmsxWeAnxldrJmbB0v+YfPg44MbAE7eohN7nwvKHcJaDqSrAL1C1Fg==

    String enc = utils.encrypt("1234567890987654", content);
    System.out.println("加密后的数据：" + enc);

//    String des3 = utils.desCrypt("1234567890987654",  "LYNoOfAFG2hcTT9nol1vdIzb3phRmV5WLJZc2vTNT3K9UTSPG9mxiY0n4loUB2T7es9qH1JIDA48VC3lTFurc1SfmSOa6P7viZTTSZU1VnkkxdDgE9YeLtmtVowZ7QLMKxyCdS21MfzlK4Hl8T1agErIuN9Oo6s+ZuGB4I7IcoKAbWzEufvjzwPbBZtY64HP8iIfy+7M6A6QqltEtC5rNPNeAC+4hY+oJAhFK6iHaL0GXzNnxM+zalzZoGOpucKlWOnmACSaQ5Lu2yO8o8NxDC6V7OlcTWD5qBkFFFWBzxWMgIzb5+jJA7Bw4FEIH5g6BDKP50KI2M0Ec2ezv/wrQF6uBgPqvrh/qZYFYTbryP7ocsl7WbqwEmzvR1p0HBslBFi5Eplp//jqYaqomHgHV3V/7Vyr+XhhbyyZ5QJqhFsNk/S3uyDMpmPEA1FVj7xgUKUnPlea5s2H2Sg1HiwlrSBm8NMniUFmyhpjH10ShUE=");
//    System.out.println("解密后的参数为:" + des3);

    String url = "http://111.124.33.31:8009/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=GetCreateDataAction&vailduserlogin=false&encodeData=";
//
    System.out.println("scan url = " + url + enc);
    System.out.println(url + enc);
//    System.out.println("query url = " + url + enc2);

  }
}