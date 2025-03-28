package ajaxdzda.hfgjjaction;

import basic.BasicStringUtil;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.*;

public class UploadUtil
{
    public static boolean processUploadRequest(HttpServletRequest request, Map<String, Object> params)
    {
        String saveDir = (String)params.get("saveDir");
        String charset = (String)params.get("charset");

        if (BasicStringUtil.isNullString(charset))
        {
            charset = "GBK";
        }

        String key = null;
        String value = null;
        try
        {
            if (ServletFileUpload.isMultipartContent(request))
            {
                DiskFileItemFactory factory = new DiskFileItemFactory();
                factory.setSizeThreshold(102400);
                factory.setRepository(new File(saveDir));

                ServletFileUpload fileUpload = new ServletFileUpload(factory);

                fileUpload.setHeaderEncoding(charset);

                List list = fileUpload.parseRequest(request);
                Iterator itr = list.iterator();
                while (itr.hasNext())
                {
                    FileItem item = (FileItem)itr.next();

                    if (item.isFormField())
                    {
                        key = item.getFieldName();
                        value = item.getString(charset);
                        params.put(key, value);
                    }
                    else
                    {
                        String fileName = item.getName();
                        if ((fileName != null) && (!fileName.trim().equals("")))
                        {
                            fileName = fileName.substring(fileName.lastIndexOf("\\") + 1);

                            InputStream in = item.getInputStream();

                            String filePath = saveDir + File.separator + UUID.randomUUID().toString() + fileName;
                            FileOutputStream out = new FileOutputStream(new File(filePath));

                            byte[] buffer = new byte[1024];
                            int len;
                            while ((len = in.read(buffer)) > 0)
                            {
                                out.write(buffer, 0, len);
                            }
                            out.flush();
                            out.close();
                            in.close();

                            List fileList = null;
                            if (params.containsKey("fileList"))
                            {
                                fileList = (List)params.get("fileList");
                            }
                            else
                            {
                                fileList = new ArrayList();
                                params.put("fileList", fileList);
                            }

                            Map temp = new HashMap();
                            temp.put("filePath", filePath);
                            temp.put("fileName", fileName);
                            fileList.add(temp);
                        }
                    }
                }

            }
            else
            {
                request.setCharacterEncoding(charset);

                Enumeration it = request.getParameterNames();
                while (it.hasMoreElements())
                {
                    key = (String)it.nextElement();
                    value = request.getParameter(key);
                    params.put(key, value);
                }
            }

            return true;
        }
        catch (UnsupportedEncodingException e)
        {
            System.out.println("上传表单的输入项" + key + "的取值编码方式错误");
            e.printStackTrace();
        }
        catch (FileNotFoundException e)
        {
            System.out.println("找不到文件");
            e.printStackTrace();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        catch (FileUploadException e)
        {
            System.out.println("上传中断异常: Could not parse multipart servlet request");
            e.printStackTrace();
        }

        return false;
    }
}