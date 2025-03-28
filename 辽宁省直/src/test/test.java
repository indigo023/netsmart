package test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;

import org.apache.tools.tar.TarEntry;
import org.apache.tools.tar.TarInputStream;

public class test
{
	public static void createDirectory(String outputDir, String subDir)
	{
		File file = new File(outputDir);
		if ((subDir != null) && (!subDir.trim().equals("")))
		{
			file = new File(outputDir + "/" + subDir);
		}
		if (!file.exists())
		{
			if (!file.getParentFile().exists())
			{
				file.getParentFile().mkdirs();
			}
			file.mkdirs();
		}
	}

	public static void main(String[] args)
	{
		String selSql = "SELECT * FROM TABLES WHERE AJ_CODE=1";
		String substring = selSql.substring(selSql.indexOf("FROM") + 4, selSql.indexOf("WHERE"));
		System.out.println(substring);
	}

	public static boolean unTarGz(File file, String outputDir) throws IOException
	{
		boolean flag = false;
		System.out.println("unTarGz start now---" + outputDir);
		TarInputStream tarIn = null;
		try
		{
			tarIn = new TarInputStream(new GZIPInputStream(new FileInputStream(file)), 2048);

			createDirectory(outputDir, null);

			TarEntry entry = null;
			while ((entry = tarIn.getNextEntry()) != null)
			{
				if (entry.isDirectory())
				{
					entry.getName();
					createDirectory(outputDir, entry.getName());
				}
				else
				{
					File tmpFile = new File(outputDir + "/" + entry.getName());
					createDirectory(tmpFile.getParent() + "/", null);
					OutputStream out = null;
					try
					{
						out = new FileOutputStream(tmpFile);
						int length = 0;

						byte[] b = new byte[2048];

						while ((length = tarIn.read(b)) != -1)
						{
							out.write(b, 0, length);
						}
					}
					catch (IOException ex)
					{
						throw ex;
					}
					finally
					{
						if (out != null)
						{
							out.close();
						}
					}
				}
			}
			flag = true;
		}
		catch (IOException ex)
		{
			throw new IOException("解压归档文件出现异常", ex);
		}
		finally
		{
			try
			{
				if (tarIn != null)
				{
					tarIn.close();
				}
			}
			catch (IOException ex)
			{
				throw new IOException("关闭tarFile出现异常", ex);
			}
		}
		return flag;
	}
}