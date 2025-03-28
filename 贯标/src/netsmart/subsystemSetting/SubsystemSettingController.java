package netsmart.subsystemSetting;

import net.sf.json.JSONObject;
import netsmart.subsystemSetting.service.SubsystemSettingService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/subsystemSetting/SubsystemSettingController"})
public class SubsystemSettingController {
    @RequestMapping(value = { "/getAllSubsystem" }, produces = { "application/json;charset=UTF-8" })
    @ResponseBody
    public String getAllSubsystem(HttpServletRequest request)
    {
        Map<String, Object> result = SubsystemSettingService.getAllSubsystem();
        return JSONObject.fromObject(result).toString();
    }
    @RequestMapping(value = { "/getUsersMenus" }, produces = { "application/json;charset=UTF-8" })
    @ResponseBody
    public String getAll(HttpServletRequest request, HttpSession session)
    {
        String subsystemId = request.getParameter("subsystemId");

        Map<String, Object> result = SubsystemSettingService.getUsersMenus(subsystemId, session);
        return JSONObject.fromObject(result).toString();
    }
    @RequestMapping(value = { "/updateUsersMenus" }, produces = { "application/json;charset=UTF-8" })
    @ResponseBody
    public String getTreeByIdentity(HttpServletRequest request)
    {
        String submitData = request.getParameter("submitData");
        String subsystemId = request.getParameter("subsystemId");

        Map<String, Object> result = SubsystemSettingService.updateUsersMenus(submitData, subsystemId);
        return JSONObject.fromObject(result).toString();
    }
}

