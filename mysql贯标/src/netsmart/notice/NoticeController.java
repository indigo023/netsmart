package netsmart.notice;

import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import netsmart.notice.service.NoticeService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/notice/NoticeController")
public class NoticeController {
    @RequestMapping(value="/release", produces="application/json;charset=UTF-8")
    @ResponseBody
    public String release (HttpServletRequest request)
    {
        String userCode = (String)request.getSession().getAttribute(SessionDefine.UserCode);
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String receiveBranch = request.getParameter("receiveBranch");
        Map<String, Object> result = NoticeService.release(userCode, title, content, receiveBranch);

        return JSONObject.fromObject(result).toString();
    }
    @RequestMapping(value="/getList", produces="application/json;charset=UTF-8")
    @ResponseBody
    public String getList (HttpServletRequest request)
    {
        String userCode = (String)request.getSession().getAttribute(SessionDefine.UserCode);
        Map<String, Object> result = NoticeService.getList(userCode);

        return JSONObject.fromObject(result).toString();
    }
    @RequestMapping(value="/read", produces="application/json;charset=UTF-8")
    @ResponseBody
    public String read (HttpServletRequest request)
    {
        String userCode = (String)request.getSession().getAttribute(SessionDefine.UserCode);
        String noticeId = request.getParameter("noticeId");
        Map<String, Object> result = NoticeService.read(userCode, noticeId);

        return JSONObject.fromObject(result).toString();
    }
    @RequestMapping(value="/revoke", produces="application/json;charset=UTF-8")
    @ResponseBody
    public String revoke (HttpServletRequest request)
    {
        String userCode = (String)request.getSession().getAttribute(SessionDefine.UserCode);
        String noticeId = request.getParameter("noticeId");
        Map<String, Object> result = NoticeService.revoke(userCode, noticeId);

        return JSONObject.fromObject(result).toString();
    }
}
