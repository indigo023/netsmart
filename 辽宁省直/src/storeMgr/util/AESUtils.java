package storeMgr.util;

import java.util.ArrayList;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.axiom.om.util.Base64;
import org.apache.commons.lang.RandomStringUtils;

import net.sf.json.JSONArray;

public class AESUtils
{
	public static String createKeyIv()
	{
		List list = new ArrayList();
		list.add(RandomStringUtils.randomAlphanumeric(16));
		list.add(RandomStringUtils.randomAlphanumeric(16));
		return JSONArray.fromObject(list).toString();
	}

	public static String decrypt(String data, String keyIvStr)
	{
		try
		{
			JSONArray keyIv = JSONArray.fromObject(keyIvStr);
			String key = keyIv.getString(0);
			String iv = keyIv.getString(1);

			byte[] encrypted1 = Base64.decode(data);

			Cipher cipher = Cipher.getInstance("AES/CBC/NOPadding");
			SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
			IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

			cipher.init(2, keyspec, ivspec);
			byte[] original = cipher.doFinal(encrypted1);
			return new String(original);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return null;
	}

	public static String encrypt(String data, String keyIvStr)
	{
		JSONArray keyIv = JSONArray.fromObject(keyIvStr);
		String key = keyIv.getString(0);
		String iv = keyIv.getString(1);
		try
		{
			Cipher cipher = Cipher.getInstance("AES/CBC/NOPadding");
			int blockSize = cipher.getBlockSize();

			byte[] dataBytes = data.getBytes();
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

			return Base64.encode(encrypted);
		}
		catch (Exception e) {
			e.printStackTrace();
		}return null;
	}
}