package getBankEtl.util;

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
      if (plaintextLength % blockSize != 0) {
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
    }
    return null;
  }
  
  public String asciiToString(String value)
  {
    StringBuffer sbu = new StringBuffer();
    String[] chars = value.split(",");
    for (int i = 0; i < chars.length; i++) {
      sbu.append((char)Integer.parseInt(chars[i]));
    }
    return sbu.toString();
  }
  
  public static void main(String[] args)
  {
    AESUtils utils = new AESUtils();
    String content = "����";
    System.out.println(content);
    
    String enc = utils.encrypt("1234567890987654", content);
    System.out.println("���ܺ�����ݣ�" + enc);
    
    enc = "ahuKpjR91tbI/a1Ydj4LbQrzlxoJa9JhFm0P5mBcYXQypSTVrCoztYPpOSY7epm/";
    enc = "/0kR71MM8poSauE7OIQ8VpbcqQEgwzHiz5ygczGteCi8GSP+gNPZzgRzjm81dQgmbTLm7FIxM6aj8xOCHunbFjkEYn91/oBvn/z9sCGvlCcHxmgHKy7Fa/DWcoTDjqAr++aUnRfgy9mdxOFjoNGd87ibQApxjFsAwomY7LTVPb57bkBmKWEl27gTWBptCOWl2BPKiUI/i3QoxO3QfEzAPpSGCDPhBgy/qyNYDUVeZHk=";
    



    String des = utils.desCrypt("1234567890987654", enc);
    System.out.println("���ܺ�Ĳ���Ϊ:" + des);
  }
}
