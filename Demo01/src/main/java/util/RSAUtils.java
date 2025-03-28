package util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

public class RSAUtils
{

	public static final String CHARSET = "UTF-8";
	public static final String RSA_ALGORITHMWX = "RSA/ECB/NoPadding";
	public static final String RSA_ALGORITHM = "RSA";
	public static final String RSA = "RSA";

	/**
	 * 
	 * 创建秘钥对
	 * 
	 * @param keySize 秘钥长度
	 * @return
	 */
	public static Map<String, String> createKeys(int keySize)
	{
		// 为RSA算法创建一个KeyPairGenerator对象
		KeyPairGenerator kpg;
		try
		{
			kpg = KeyPairGenerator.getInstance(RSA_ALGORITHM);
		} catch (NoSuchAlgorithmException e)
		{
			throw new IllegalArgumentException("No such algorithm-->[" + RSA_ALGORITHM + "]");
		}

		// 初始化KeyPairGenerator对象,密钥长度
		kpg.initialize(keySize);
		// 生成密匙对
		KeyPair keyPair = kpg.generateKeyPair();
		// 得到公钥
		Key publicKey = keyPair.getPublic();
		String publicKeyStr = Base64.encodeBase64URLSafeString(publicKey.getEncoded());

		// 得到私钥
		Key privateKey = keyPair.getPrivate();
		String privateKeyStr = Base64.encodeBase64URLSafeString(privateKey.getEncoded());
		Map<String, String> keyPairMap = new HashMap<String, String>();
		keyPairMap.put("publicKey", publicKeyStr);
		keyPairMap.put("privateKey", privateKeyStr);


		return keyPairMap;
	}

	/**
	 * 得到公钥
	 * 
	 * @param publicKey
	 *            密钥字符串（经过base64编码）
	 * @throws Exception
	 */
	public static RSAPublicKey getPublicKey(String publicKey) throws NoSuchAlgorithmException, InvalidKeySpecException
	{
		// 通过X509编码的Key指令获得公钥对象
		KeyFactory keyFactory = KeyFactory.getInstance(RSA);
		X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
		RSAPublicKey key = (RSAPublicKey) keyFactory.generatePublic(x509KeySpec);
		return key;
	}

	/**
	 * 得到私钥
	 * 
	 * @param privateKey
	 *            密钥字符串（经过base64编码）
	 * @throws Exception
	 */
	public static RSAPrivateKey getPrivateKey(String privateKey) throws NoSuchAlgorithmException, InvalidKeySpecException
	{
		// 通过PKCS#8编码的Key指令获得私钥对象
		KeyFactory keyFactory = KeyFactory.getInstance(RSA);
		PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKey));
		RSAPrivateKey key = (RSAPrivateKey) keyFactory.generatePrivate(pkcs8KeySpec);
		return key;
	}

	/**
	 * 公钥加密
	 * 
	 * @param data
	 * @param publicKeyStr
	 * @return
	 */
	public static String publicEncrypt(String data, String publicKeyStr)
	{
		try
		{
			RSAPublicKey publicKey = RSAUtils.getPublicKey(publicKeyStr);
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, publicKey);
			return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), publicKey.getModulus().bitLength()));
		} catch (Exception e)
		{
			throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
		}
	}
	/**
	 * 公钥加密
	 * 
	 * @param data
	 * @param publicKey
	 * @return
	 */
	public static String publicEncrypt(String data, RSAPublicKey publicKey)
	{
		try
		{
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, publicKey);
			return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), publicKey.getModulus().bitLength()));
		} catch (Exception e)
		{
			throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
		}
	}

	/**
	 * 私钥解密
	 * 
	 * @param data
	 * @param privateKey
	 * @return
	 */

	public static String privateDecryptWX(String data, RSAPrivateKey privateKey)
	{
		try
		{
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHMWX);
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), privateKey.getModulus().bitLength()), CHARSET);
		} catch (Exception e)
		{
			throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
		}
	}
	/**
	 * 私钥解密
	 * 
	 * @param data
	 * @param privateKey
	 * @return
	 */

	public static String privateDecrypt(String data, RSAPrivateKey privateKey)
	{
		try
		{
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), privateKey.getModulus().bitLength()), CHARSET);
		} catch (Exception e)
		{
			throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
		}
	}

	/**
	 * 私钥加密
	 * 
	 * @param data
	 * @param privateKey
	 * @return
	 */

	public static String privateEncrypt(String data, RSAPrivateKey privateKey)
	{
		try
		{
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, privateKey);
			return Base64.encodeBase64URLSafeString(rsaSplitCodec(cipher, Cipher.ENCRYPT_MODE, data.getBytes(CHARSET), privateKey.getModulus().bitLength()));
		} catch (Exception e)
		{
			throw new RuntimeException("加密字符串[" + data + "]时遇到异常", e);
		}
	}

	/**
	 * 公钥解密
	 * 
	 * @param data
	 * @param publicKey
	 * @return
	 */

	public static String publicDecrypt(String data, RSAPublicKey publicKey)
	{
		try
		{
			Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, publicKey);
			return new String(rsaSplitCodec(cipher, Cipher.DECRYPT_MODE, Base64.decodeBase64(data), publicKey.getModulus().bitLength()), CHARSET);
		} catch (Exception e)
		{
			throw new RuntimeException("解密字符串[" + data + "]时遇到异常", e);
		}
	}

	private static byte[] rsaSplitCodec(Cipher cipher, int opmode, byte[] datas, int keySize)
	{
		int maxBlock = 0;
		if (opmode == Cipher.DECRYPT_MODE)
		{
			maxBlock = keySize / 8;
		}
		else
		{
			maxBlock = keySize / 8 - 11;
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int offSet = 0;
		byte[] buff;
		int i = 0;
		try
		{
			while (datas.length > offSet)
			{
				if (datas.length - offSet > maxBlock)
				{
					buff = cipher.doFinal(datas, offSet, maxBlock);
				}
				else
				{
					buff = cipher.doFinal(datas, offSet, datas.length - offSet);
				}
				out.write(buff, 0, buff.length);
				i++;
				offSet = i * maxBlock;
			}
		} catch (Exception e)
		{
			throw new RuntimeException("加解密阀值为[" + maxBlock + "]的数据时发生异常", e);
		}
		byte[] resultDatas = out.toByteArray();
		IOUtils.closeQuietly(out);
		return resultDatas;
	}

	public static void main(String[] args) throws NoSuchAlgorithmException, InvalidKeySpecException
	{
		String publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAIfw7Vpo83D-nAOlTl3SlzeGyWwobWZZrl4wgaAbqeR3BJ64ZJuOtQWHOa8Ro5cu5igUw9Igy5nyQzvoN4wB7tkCAwEAAQ";
		String privateKey = "MIIBVAIBADANBgkqhkiG9w0BAQEFAASCAT4wggE6AgEAAkEAh_DtWmjzcP6cA6VOXdKXN4bJbChtZlmuXjCBoBup5HcEnrhkm461BYc5rxGjly7mKBTD0iDLmfJDO-g3jAHu2QIDAQABAkB02X5cQWxIC0L1y0jyUstSmlRW2OU4ngvIwK8bfcvqKbJQ-cTW5gTh8qU3GalMe1qD36qHwfx3RfgnJbCHf4OBAiEA3dmhTc7Ptgmj56_uBGJ57ArXdgQJQkcKjNSzCUXMjmkCIQCc3elOFYCt-btFC9Y3GPJeDcKphwPc2CP80XTnZPEu8QIgEpBfew9POkBcQsrp89v5r9LIbMuxqqYfL-GsiZ4Zm-ECIGgCg7UwcLfqRA9N_-VcdyeBvDanvRnrfkEdqIPc3EYhAiEA0-mWibmW4aUmv0KG66eYXfIMN1JAruqIUBuCiDORjXQ";

		String pri = "aT-CVRxKm6UVMFn1LZNggbygQCGNIDFIjr8Sy-TErOXpKGFOf3bOkd-2dHniFr_ycv0NO8VoRzoQiG0M_781mFe7mgHFO-gd2qiELDg9_VKGm3grg-MS2gt7H0YHocG2pHlrM4HHpmK4XZuprtgggLyWBzgpkKVnHUBd3wUed_cDD0Kz1Xj2V0v8Y4qNRy-ug9dzMq8ggN06ACjUxhs6rJ_xDIHxilUYoQrIPQOnODnr18VpxbFXKA6RcRa8TvH6N8KJD33rzSm4uVi7VDhqOdUswvRL_-M7xGkNxw6d75lmZa37s3ldONFKFd6dj27qhGTzn_RFYnUoYcmAkE6Skoclz4MT-H-TuVjrf66IlHa27v1KLM1JzXAmPIXQLMyHm8R3M4auWcy8nJn6snPCZqIUJzJT2gRT-tr-j4UXVhE07bu4QowwEaCeVEXK9xRFKUkKbuiVOlvi5bo6UfGql4V49ImNZQcROzsJzx6TE8AExHgqIxqWfVuSncAT4_AQPGOH6kvLTQTYmPZ31QZaKRd4U09rcOagjyPm4vsEerdgVWx2PGcA-3DU7Bt1kRsifWlMi1Scr5DqyxI1gvGO0h05fi34GSOX6ATIWZOnYPCuG7yCsfSBHg2yUVciBzX_Z41O_gFxRVRc9Elr7rEd8G5bygPYbh3BzWHoc1cSacU&time=1619417443416";

		//String str = "&mode=scan&AJ_CODE=2018000200100008&BUSINESS_CODE=P1&AJ_BRANCH=00087104&AJ_SCANBRANCH=00087104&USER=WANGTING&FLOW_CODE=0&AJ_NAME=测试&AJ_DATE=20190915&FIELD01=-2927113&FIELD02=20190915&FIELD03=P1&FIELD04=&FIELD05=&FIELD06=&FIELD07=测试&FIELD08=&TIME=123456";
		String single ="{'FIELD01':'362330199001230255','FIELD02':'20210422','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'HY00'}";
		String str = "{'FIELD01':'420116199611123752','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'HY01', 'FIELD05':'张三','FIELD06':'未婚','FIELD07':'20210423','FIELD08':'HY'}";

		String marrySingle = "{'FIELD01':'420116199611129999','FIELD02':'20210727','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'HY01', 'FIELD05':'张三','FIELD06':'离异','FIELD07':'20210423','FIELD08':'HY','CALLBACK_URL':'https://www.baidu.com'}";
		String marryDouble = "{'FIELD01':'425616199645457078','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'HY02', 'FIELD05':'李四','FIELD06':'已婚','FIELD07':'20210423','FIELD08':'HY','FIELD09':'20200101','FIELD10':'王五','FIELD11':'42011619961123'}";

		String bz01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'王五','PDF_TYPE':'BZ01', 'FIELD05':'李四','FIELD06':'张三','FIELD07':'420116199611123968','FIELD08':'男','FIELD09':'20200101','FIELD10':'20201223','FIELD11':'地球中国'}";

		String bdc01 = "{'FIELD01':'362330199001230255','FIELD02':'20210422','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'BDC01','FIELD05':'张三','FIELD06':'BDC01','FIELD07':'20210425','FIELD08':'王五','FIELD09':'123456789000','FIELD10':'是','FIELD11':'200','FIELD12':'其他信息'}";


		String qs01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'12345789','PDF_TYPE':'QS01', 'FIELD05':'李四','FIELD06':'987654321','FIELD07':'159753','FIELD08':'赵六','FIELD09':'20210423','FIELD10':'qs01','FIELD11':'税收','FIELD12':'123','FIELD13':'备注信息'}";

		String fp01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'12345789','PDF_TYPE':'FP01', 'FIELD05':'李四','FIELD06':'123654787','FIELD07':'20210423','FIELD08':'666','FIELD09':'购买方名称','FIELD10':'999','FIELD11':'销售方名称','FIELD12':'货物','FIELD13':'111','FIELD14':'555','FIELD15':'备注信息'}";

		String bx01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'张三','PDF_TYPE':'BX01', 'FIELD05':'李四','FIELD06':'王五','FIELD07':'4201161996123456','FIELD08':'666','FIELD09':'222','FIELD10':'999'}";

		String sy01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'张三','PDF_TYPE':'SY01', 'FIELD05':'李四','FIELD06':'王五','FIELD07':'4201161996123456','FIELD08':'单位','FIELD09':'失业时间','FIELD10':'失业原因'}";

		String gs01 = "{'FIELD01':'420116199611123758','FIELD02':'20210423','FIELD03':'tq001','FIELD04':'12345789','PDF_TYPE':'GS01', 'FIELD05':'李四','FIELD06':'企业名称','FIELD07':'湖北武汉','FIELD08':'666','FIELD09':'20210423','FIELD10':'999','FIELD11':'法定代表人','FIELD12':'登记机关名称','FIELD13':'111'}";

		String marrySingle1 = "{'FIELD01':'42011619969999','FIELD02':'20210511','FIELD03':'tq001','FIELD04':'于智琦','PDF_TYPE':'HY01', 'FIELD05':'张三','FIELD06':'未婚','FIELD07':'20210423','FIELD08':'HY', 'CALLBACK_URL':'https://www.baidu.com'}";

		String data = "&business_code=GJ036&field01=-9999";

		String data2 = "&business_code=WT_GJ_ZYZYZ01&mode=scan&aj_scanbranch=100&name=李波&aj_branch=100&user=wt&flow_code=0&aj_name=测试&aj_date=20200417&time=1628911588074&field01=21321914112632&field02=20210325&field03=tq&field04=1234567891011&field05=00123&field06=000123456789987&field07=于智琦&field08=0&field09=85902110&field10=身份证&hyzk=20&isbz=0&callbackUrl=85902110&confirm_flag=true&pdf_Type=QZ03&pdfType=QZ03&istyjr=0";

		String data3 = "&field01=20210802211519&business_code=WT_DK_QFZH01&pdf_type=FACEVIDEO";

		String video = "&field01=20210804090250&id=1234&flow_code=0&business_code=WT_DK_QFZH01";


		String video2 = "&FIELD01=20210804090250&ID=10120150610012&DATA01=赵六&DATA02=ChickenRabbit.java&DATA03=30&DATA04= &DATA05=370481198105201838&DATA06=20&DATA07=13181018803&DATA08=滨城区杨柳雪镇财政所&DATA09= &DATA10=滨城区杨柳雪镇&DATA11=4591.60&DATA12=阮芬&DATA13=2&DATA14=30&DATA15= &DATA16=370181197910090041&DATA17=13181018803&DATA18=滨城区水利局&DATA19= &DATA20= &DATA21=4853.20&DATA22=滨州市渤海十七路闻鹊佳苑&DATA23=605395.00&DATA24=山东滨州中盛国呈置业有限公司&DATA25= &DATA26= &DATA27=172.97&DATA28=15&DATA29=260000.00&DATA30=336000.00&DATA31= &DATA32=ChickenRabbit.java&DATA33=6&DATA34=2&DATA35=0";

		String trans = "&field01=WT_TQ_ZF01701202107290004&business_code=WT_TQ_ZF01";

		String lhjy = "&BUSINESS_CODE=WT_GJ_ZYZYZ01&FIELD01=2021079999983199505260414GJ_ZYZYZ01&FIELD02=市中心本部&FIELD03=张三&FIELD04=13376299880&FIELD05=01&FIELD06=320483199505260403&FIELD07=建行渤海支行&FIELD08=测试银行&FIELD09=建行&FIELD10=11111111&FIELD11=13376299880&time=1626346320872&user=wt";

		String fileNum = "businessCode=ln006&pdf_type=DZHT&field01=-4147629&field02=&field03=张新章&field04=130424199007202215&field05=邯郸市住房公积金管理中心&field06=张新章&field07=null&field08=null&field09=张新章 王婷婷 &field10=130424199007202215 130730198911201228 &field11=邯山区雪驰路（309国道）以北、高速西街以西，地铁路以南金水苑4号楼1单元503号&field12=600000.00&field13=360&field14=20210826&field15=20510826&field16=3.250&field17=0001&field18=邯郸诚悦房地产开发有限公司&field19=0405000219300244115&Field20=一&field21=等额本息&field22=2611.22&field23=&field24=null&field25=&field26=&field27=邯郸市住房公积金管理中心&field28=与第三方催收机构&field29=第三方催收机构&Field30=第三方催收机构&field31=第三方催收机构&field32=张新章 王婷婷 &field33=5&field34=20210826&field35=15075057302&field36=房屋&field37=邯山区雪驰路（309国道）以北、高速西街以西，地铁路以南金水苑4号楼1单元503号&field38=81.44&field39=764559.00&Field40=null&field41=冀(2021)邯郸市不动产证明第0030796号&Field42=王婷婷&Field43=130730198911201228&Field44=张新章&Field45=130424199007202215&Field46=&Field47=";

//		String encodedData = RSAUtils.publicEncrypt(fileNum, RSAUtils.getPublicKey(publicKey));
//		System.out.println("加密后，密文：");
//		System.out.println(encodedData);

		String encodedData1 = "BuApQTnk_dczLUotGdsBM60tj4WzYMIq6CaLvfPKpVgI_OnEfi9xpuWPWhDGtkclEs9kBW5JWicxNBUqjs4GfE_U854WGTF4h2zEXZFmEukqIQBpvSAy9e7zwLyAEtSFhJ9d-WXyU_T1_Z6yYV8D8fb0aH1wkSYCi4CWqcTQEFh8h0zv9Ntz61lXn5QA4_8tju_JaXTPWFd3vPbIOGBkEaAJLd14mHvc0k5kXfLLwJotHYGeRu8oUamc5SMQAtR7Hesge2SYnEolOM-8Zt4dqtGCx8_o1V9pr_fcJQjIDWmhXihr2sjSnwwa2d3aWK26r1qFOcnUHbUjDuMcg4psNzKdql0-Rece_eYcVR_MmpQpOMCDKdn7nwmE4MTMeVui889d3GTQc6NgDGngBqwyI2A6GG--jNSQLQFcUhREFlMfMFPLwxOwrTpHWOOiPx_v-mYgQCTCKW0kdNbsVMfu6z-Ll_y5tG_OUzGRKRZRDTBuSYWBt-qHmIK7dTX-CgAOKROjNVvucJh3gaYZtmDfJO9Fr49u79Yoowlwg2dcq4cszdwES9PEVImqHP2WQyXj7DeqmJQkvExV-3I551z8mzBxUb1vROciRpEbFkv3LUsuKfcrsUnQr3BuKoZnr7aD4AZzbULc09q8axAmFVQ-H2ySK1JMU3b_yvdtwgap_eZF5bGcnWZg4Eo9uo0hMnaYLjNxxSSxyxz8W7ZfnP45a--YxWxSUG9IBuBhrKr0YMCh0C3PDGgydoueqGCqjgKohPo7oxIpesmwBn1GorkfImfUaokAFn4Ug3SY8ZG2znF1ftMWWk577PaM54B_etUXyS4GUP3WoJYwQWulnt462GCmtoY1iOS5ZWzapeGA9US6qH5a3yDGL_qERfd_vzUR9yqZyhBunr-DhTP2PqXU_LBw6hshwAcgMWU5X5oMCcUcYvLLAUs4gPBpZ-BOmwA6qNuEO4aIzCurhaxfsxrrh-9EL6K_u7-tjW2s6CHJm2gFtShGGmuFizOTxvZRxN8wAqhkq8mclJ_sqOutwtBSMc18s6xM6CSzmGQURrOg-bEPU0MYlL0UKuBY4xeq3L8MKYLf1FkO_FUvgTUnMb97PAmPawVZQmwW06oaUreKm22ukO1Gr_36DyAUy_prtS0tXuMsrgc-xGlJFckUrorJV7pMuK_qyAqDHAoALdlpvKEekTzr0llRLDcAmkPJScAFmKaTUFub9AOZw0ecjlWcQS9W5nXd1PqRD1gbCK36mz6MYAkNviTJPhI0LPH_N_6MH_hZlx_58rl8CdLpgIcKojPmlC6_UpNTQjgFRooenuoOqRZomblj-bGM66-w7jD7m7Up8TWnsOXV3mC5NUT3_W7DgWTNS7KXx6-LHY8hIiBzWGoE4eRrAWSyK9ct7l2pnHCLJpZcpiZFwpAUQbWuZX_nOA0W9RVGKtabHmGm3XsEugoywVlzWcR6HllbqKSSYob8Wy-vQyvGAl5PAK-KUeM_nL8HETNAGddkPF6xm9YbhHs0ke3qsLA6LXJ51hk7SeuZyXpYnrUSa072L4EHtDF8JR2nMYRjbYD8WxT987EJQNR-byt5E1Po_0KBl6SHx1yi6SE32jfV7HVyQc73AjuldcDnaoyPz5ZsdJBSgj-SKpweTwGi94BxR2_ivDkwTy0vR8Amcf4vPXTPDso7P26U1QMtICZYYNnmpHAbBRkDmwp8Waeym4ExHZsdoTH-TjDHuaNt-M-RN-sdNk0nTJQ-rEPlOI5b7ac4ZiBXLT2WHpFrTkVGDNntp6JZXk86BgyJfRAsEFLpy-QAmfpZFXZP27srj9ACAcobRdYlurqs-M0EealQr8EK_5Zmcuu0H2_PE3WJsxy8dsWqRtLZLDGO-hU8BS6t1FaCk_-vMk7UJGHGfPhM9NEWnA1CIW9Bmy80Sm5QgRQV98cSEyhNKAcoRd9lSEMWbK-3QVifwaIUvGqGDKL11sYSZGvcBmWJ9apagwv4ydV0zJQxo_Ge0CTGan7CMkMTYKrC6Jl-klPwQLuFzRvHbdS1zoUHbDzA";

		//String lc = "a4qAbVaaAXvSjPUbH8l_9sl91K3CMzlvCWMXLXbouzXjL4oMPPxCit_P4G40GsnnZqbx5aNP7Bqv0h53zDZ0kDfvqdVuhxbbDE3aSKWHuNaDPHUiGq5t4xNXRKEdsviFtezukGruwDjAK5FDux3n8h7lF8ToL0GQvjMxJZItZOJ_TYfwJlQdMInH1zSli49Gm9C7MGNkz5GFxP9Dl5P78hpMwgheUayCmsxyu2RzBzuqPVr4bcqzusnd6504PAfEUZO2Q_hL7i290NbE3pxo-4B-qn7FAJEMEpYmPHR14I_URoquXAx6z3LwgmyAZIZdV_xHRUvKTFSAfQfhjJmyCRKfRMS_oUXjlP5IlcP5un7M_ohobGgdNzVSW2oGt2bUZwyhh9Vd_U36uEFN0_SRToCOdwMIR-zXjJFs8hzHi9ZzD2oTdnMFVMtB8XA9GYPce9yTgS5IAoG3_b2b7rfBfEX3jOyKmv8IOaTStZBF6VCBKDg-yOzp7jMH3WzNjq54P86YcFBTwWjF1qBf4ttPZwEF9M9JCxr7ZQCzPawvWPOy6cpyep7nqTnfcEFYC_--1NUR4GX14uaUmnDGI8C5jWtTtiEcuFXtZ3a21JoGP4i2i_4Sh_QhMQSdvmOrzGRI0Vf1SqhZtTSqZ-Xu8DCXgSzGKUbGbyk9dAGqu4waBe2Ciyn0o6P9VjCAFjHXf63CX8SR02lOZ_KCTbwwXdZ_mMDlb5yPSTfSTDwCCrhySUWeAg71BKrkgKY1sL2SFO2Yb3gsL-CCKw88f5rdpUkL8ubqxaKIq8Ai-jI4EiWhutCd0Fe0Y7y4L3O4V7zNF1fIbD8qbK2SVASf2nEuP7G3UAai6927PEVWLKF9EPCU--grqp6e3kp-MNLb_gg8Sx4fhSrmUp_SqjxqD2gYbOqMM1RK831yrgtXoRngQ7-tAYhT_uWDOkRjX31xQ9xSXLeS7KHnTftUbxFNwClc6nuVDblgjXNgm07aKOOjAnMe13p0iOpthAbpQuwRaq2v7PUmOtsOOcXJkXiCaDmMyltvHxpmh5C8kOtDCPg_bpTwkua9x0973eAA2pGvyPPypJOFCiFC98xkE2CijkAAGUNE83wYeBE7jiPMu_XQSnnLq7goSBrth2r1Q_FcjJm1iZZQUXExcvz9ZAxpzf7qwKzb75sWOY2I50J9iR1e5vfXgtEFyiLh1F34R-hEmbeFupSqhr3-yC5HEsJ_Zkn4rsWQ_Xdswu-ApUbz0UzrbJABAY_SSAmPf2HxLoP6aALcciaRT3QhXUbs9qS_1e34rxpOoo7sHl73W7gS62aqhhv6pI7QoXPT31SiGwscH9Gh1DKBWXGc5i3paxFh5ZkVsCplHhUCVH8ochX0ISAB26lYub460lviY7msTMFjL-HS2dzcyTLCQV24pmByl0UzafJ162RvQWKhFnt8LsvgeAWK5yI7KwFX_Y1cRbN9bdxQnndLAqqI39x1MokcL9ElpyHLs3y53IN-iogbibC1Rtl-Oqvckd9O3njIsY-DAQTdYglTY4eEIDB2k2WL85wPOx5GLPxF8NzgmbKiKalB55EzjNRO0F_Ti_TgMkvfkYqq47kNtihSzI85ofTdEjRzNx018W2sXDZccfGYwivxn-MU9KxeHDPpB_Ff3JStE28rWATkXs_HZW6hzO9HnEReSKrtz3n7PfIl-hBYrkstdxoPNZUMd9tCOeJfeCfgS8AJYoE-k0knMzPgldJO6IGiCs7aQiItkMj1xhUxEvfBaPiJCG261k3IJoOwa0vmR3WBgiz1EvxCEYz1bVgQDCaJOx6IfMYjZWHc3RuTwmcFy77mTfxvFz_re0YDyiNiXeVjF-dNrAdaXjxhlZtNVKMdC1jvlATjJ_iqlGo203ohLQ1nPqgWsGozotLN_SvO7N-yiE8A7loTolmY4yQAIIdir2WszAZwxxfd807TzI1gCehUVNc0X-mcdyGVhWwlid_Jo8D7wcqXmBtyx7B0oiGwnw9QIG1gHpX38JxQQQvQ7HslKh-gHWWkIhA28nGoB-9V8Q6a";
		// 372324198009176731

		String decodedData = RSAUtils.privateDecrypt(encodedData1, RSAUtils.getPrivateKey(privateKey));
		System.out.println("解密后，明文：");
		System.out.println(decodedData);

	}
}