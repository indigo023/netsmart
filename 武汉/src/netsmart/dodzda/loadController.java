package netsmart.dodzda;

import netsmart.dodzda.service.loadPicService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/dodzda/loadController")
public class loadController {
    private final Logger logger = Logger.getLogger(loadController.class.getName());


    /**
     * 4. 文件下载接口
     *
     * @param request
     * @param response
     */
    @RequestMapping(value = "/loadPic")
    @ResponseBody
    public void queryData(HttpServletRequest request, HttpServletResponse response) {

        String field01 = (String) request.getParameter("field01");
        String businessCode = (String) request.getParameter("business_code");
        String userCode = (String) request.getParameter("user_code");


        loadPicService lps = new loadPicService();
        Map zipMap = lps.downloadAllAjxxFile(field01, businessCode, userCode);
        String zipName = (String) zipMap.get("zipFileName");
        String ajCode = (String) zipMap.get("ajCode");

        DataHandler dataHandler = new DataHandler(new FileDataSource(new File(zipName)));
        setReturnData(response, dataHandler, ajCode+".zip");

    }


    public void setReturnData(HttpServletResponse response, DataHandler dhd, String zipName) {
//		response.setContentType("application/json;charset=UTF-8");
//		response.setCharacterEncoding("UTF-8");

        //1.设置文件ContentType类型，这样设置，会自动判断下载文件类型
        response.setContentType("multipart/form-data");
        //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf 或者a.zip)
        response.setHeader("Content-Disposition", "attachment;fileName=" + zipName);


        InputStream ins = null;
        OutputStream out = null;
        try {
            ins = dhd.getInputStream();
            out = response.getOutputStream();
            byte[] buf = new byte[1024];
            int length = 0;
            while ((length = ins.read(buf)) > 0) {
                out.write(buf);
            }


            out.flush();
            out.close();
            ins.close();


        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {


            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }

            if (ins != null) {
                try {
                    ins.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }


        }


        //测试方法：
//		getFileFromInput(ins);


    }

}
