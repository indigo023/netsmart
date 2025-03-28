package getBankEtl.util;

import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yanjie
 * @date 2020��5��17��
 */
public class JianHangAesUtil
{
	/**
	 * ����
	 * 
	 * @param content
	 *            ��Ҫ���ܵ�����
	 * @param password
	 *            ��������
	 * @return
	 */
	public static byte[] encrypt(String content, String password)
	{
		try
		{
			KeyGenerator kgen = KeyGenerator.getInstance("AES");
			
			
			
			
			
//			kgen.init(128, new SecureRandom(password.getBytes()));

			
			
				SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
				secureRandom.setSeed(password.getBytes());
				kgen.init(128, secureRandom);



			SecretKey secretKey = kgen.generateKey();
			byte[] enCodeFormat = secretKey.getEncoded();
			SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");
			Cipher cipher = Cipher.getInstance("AES");// ����������
			byte[] byteContent = content.getBytes("utf-8");
			cipher.init(Cipher.ENCRYPT_MODE, key);// ��ʼ��
			byte[] result = cipher.doFinal(byteContent);
			return result; // ����
		} catch (NoSuchAlgorithmException e)
		{
			e.printStackTrace();
		} catch (NoSuchPaddingException e)
		{
			e.printStackTrace();
		} catch (InvalidKeyException e)
		{
			e.printStackTrace();
		} catch (UnsupportedEncodingException e)
		{
			e.printStackTrace();
		} catch (IllegalBlockSizeException e)
		{
			e.printStackTrace();
		} catch (BadPaddingException e)
		{
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * ����
	 * 
	 * @param content
	 *            ����������
	 * @param password
	 *            ������Կ
	 * @return
	 */
	public static byte[] decrypt(byte[] content, String password)
	{
		try
		{
			KeyGenerator kgen = KeyGenerator.getInstance("AES");
			
			
			
			
//			kgen.init(128, new SecureRandom(password.getBytes()));
			
			
			SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
			secureRandom.setSeed(password.getBytes());
			kgen.init(128, secureRandom);
			
			
			
			
			SecretKey secretKey = kgen.generateKey();
			byte[] enCodeFormat = secretKey.getEncoded();
			SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");
			Cipher cipher = Cipher.getInstance("AES");// ����������
			cipher.init(Cipher.DECRYPT_MODE, key);// ��ʼ��
			byte[] result = cipher.doFinal(content);
			return result; // ����
		} catch (NoSuchAlgorithmException e)
		{
			e.printStackTrace();
		} catch (NoSuchPaddingException e)
		{
			e.printStackTrace();
		} catch (InvalidKeyException e)
		{
			e.printStackTrace();
		} catch (IllegalBlockSizeException e)
		{
			e.printStackTrace();
		} catch (BadPaddingException e)
		{
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * ��������ת����16����
	 * 
	 * @param buf
	 * @return
	 */
	public static String parseByte2HexStr(byte buf[])
	{
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < buf.length; i++)
		{
			String hex = Integer.toHexString(buf[i] & 0xFF);
			if (hex.length() == 1)
			{
				hex = '0' + hex;
			}
			sb.append(hex.toUpperCase());
		}
		return sb.toString();
	}

	/**
	 * ��16����ת��Ϊ������
	 * 
	 * @param hexStr
	 * @return
	 */
	public static byte[] parseHexStr2Byte(String hexStr)
	{
		if (hexStr.length() < 1)
			return null;
		byte[] result = new byte[hexStr.length() / 2];
		for (int i = 0; i < hexStr.length() / 2; i++)
		{
			int high = Integer.parseInt(hexStr.substring(i * 2, i * 2 + 1), 16);
			int low = Integer.parseInt(hexStr.substring(i * 2 + 1, i * 2 + 2), 16);
			result[i] = (byte) (high * 16 + low);
		}
		return result;
	}

	/**
	 * ����
	 * 
	 * @param content
	 *            ��Ҫ���ܵ�����
	 * @param password
	 *            ��������
	 * @return
	 */
	public static byte[] encrypt2(String content, String password)
	{
		try
		{
			SecretKeySpec key = new SecretKeySpec(password.getBytes(), "AES");
			Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
			byte[] byteContent = content.getBytes("utf-8");
			cipher.init(Cipher.ENCRYPT_MODE, key);// ��ʼ��
			byte[] result = cipher.doFinal(byteContent);
			return result; // ����
		} catch (NoSuchAlgorithmException e)
		{
			e.printStackTrace();
		} catch (NoSuchPaddingException e)
		{
			e.printStackTrace();
		} catch (InvalidKeyException e)
		{
			e.printStackTrace();
		} catch (UnsupportedEncodingException e)
		{
			e.printStackTrace();
		} catch (IllegalBlockSizeException e)
		{
			e.printStackTrace();
		} catch (BadPaddingException e)
		{
			e.printStackTrace();
		}
		return null;
	}
	
	

	public static void main(String[] args) throws UnsupportedEncodingException
	{
		String content = "{\"bank04\":\"52050147360000000100\",\"bank05\":\"20210603\",\"bank03\":\"345.12\",\"bank01\":\"50667127369804171\"}";

		String a = "{\"bank05\":\"20210603\",\"bank04\":\"52050147360000000100\",\"bank01\":\"50667127369804171\",\"bank03\":\"345.12\"}";
		Map dataMMap = new HashMap();
		dataMMap.put("dataStr", a);
		
		
		content = "{\"dataStr\":{\"bank05\":\"20210603\",\"bank04\":\"52050147360000000100\",\"bank01\":\"50667127369804171\",\"bank03\":\"345.12\"}}";
//		content = dataMMap.toString();
		
		System.out.println("--------------------------:"+content);
//		Map dataMap = new HashMap();
//		dataMap.put("bank04", "52050147360000000100");
//		dataMap.put("bank05", "20210603");
//		dataMap.put("bank03", "345.12");
//		dataMap.put("bank01", "50667127369804171");
		
//		content = JSONObject.fromObject(dataMap).toString();
		
		String password = "1234567890";

		
//		// ����
//		System.out.println("����ǰ��" + content);
//		byte[] encode = encrypt(content, password);
//		// �������,��ת��16���Ƶ��ַ������������ױ���
//		String code = parseByte2HexStr(encode);
//		System.out.println("�����ַ�����" + code);
		
		
		String code = "768084F7D76D90EE591E64C008B5FF004AFC9AE3309268827121F4E5E5759EA5CC9FE664C587A39430404B1C23177E5C34568CE4AD9236902B9F5E2BE9A6A150";
		// ����
		byte[] decode = parseHexStr2Byte(code);
		byte[] decryptResult = decrypt(decode, password);
		System.out.println("���ܺ�" + new String(decryptResult, "UTF-8")); // ��ת�뾭��������

	}
}