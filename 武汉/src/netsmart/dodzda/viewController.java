package netsmart.dodzda;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@RequestMapping(value = "/netsmart/dodzda/viewController")
public class viewController {

    private final Logger logger = Logger.getLogger(viewController.class.getName());


    /**
     * 3. 影像查看接口
     * @param request
     * @param response
     */
    @RequestMapping(value = "/viewPic")
    @ResponseBody
    public void queryData(HttpServletRequest request, HttpServletResponse response) {

        String field01 = (String) request.getParameter("field01");
        String businessCode = (String) request.getParameter("business_code");
        String mode = "query";
        String userCode = (String) request.getParameter("user_code");
        String url = "/docAjxxJnxxCreateAction.do?mode=query&AJ_NAME=query&FLOW_CODE=0&AJ_BRANCH=999&AJ_SCANBRANCH=999&user=" + userCode + "&BUSINESS_CODE=" + businessCode + "&FIELD01=" + field01;

        try {
            request.getRequestDispatcher(url).forward(request, response);
        } catch (ServletException e) {
            e.printStackTrace();
            logger.error("档案查询接口异常001", e);
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("档案查询接口异常002", e);
        }

    }

}
