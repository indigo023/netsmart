package getBankEtl.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class bankAesCbcUtil
{
  public String encrypt(String data, String key)
  {
    String ivString = key;
    
    byte[] iv = ivString.getBytes();
    try
    {
      Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
      int blockSize = cipher.getBlockSize();
      byte[] dataBytes = data.getBytes();
      int length = dataBytes.length;
      if (length % blockSize != 0) {
        length += blockSize - length % blockSize;
      }
      byte[] plaintext = new byte[length];
      
      System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);
      SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
      
      IvParameterSpec ivSpec = new IvParameterSpec(iv);
      cipher.init(1, keySpec, ivSpec);
      byte[] encryped = cipher.doFinal(plaintext);
      
      return Base64.encodeBase64String(encryped);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return null;
  }
  
  public String desEncrypt(String data, String key)
  {
    String ivString = key;
    byte[] iv = ivString.getBytes();
    try
    {
      byte[] encryp = Base64.decodeBase64(data);
      Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
      SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
      IvParameterSpec ivSpec = new IvParameterSpec(iv);
      cipher.init(2, keySpec, ivSpec);
      byte[] original = cipher.doFinal(encryp);
      return new String(original);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return null;
  }
  
  public static void main(String[] args)
  {
    bankAesCbcUtil aescbc = new bankAesCbcUtil();
    
    String data = "123456ʲô��Ŷ���ðɣ�������";
    String key = "4385095701807607";
    System.out.println("----ԭ�ģ�" + data);
    String encrypt = aescbc.encrypt(data, key);
    System.out.println("���ܺ�:" + encrypt);
    String desencrypt = aescbc.desEncrypt(encrypt, key);
    System.out.println("���ܺ�:" + desencrypt);
  }
}
