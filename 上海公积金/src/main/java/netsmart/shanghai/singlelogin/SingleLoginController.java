package netsmart.shanghai.singlelogin;

import UserMgr.LoginUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import netsmart.shanghai.etl.signEtl;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 描述：单点登录
 */
@Controller
@CrossOrigin(
        origins = {"*"},
        maxAge = 3600L
)
@RequestMapping({"/netsmart/singlelogin/SingleLoginController"})
public class SingleLoginController {

    private static final Logger logger = Logger.getLogger(SingleLoginController.class.getName());
    final String verifySignUrl = systemConfigMgr.getConfigString("sign.verifySignUrl");
    final String certAlias = systemConfigMgr.getConfigString("sign.certAlias");
    //渠道编码
    private static final String CLIENT_ID = "DAXT";

    //获取授权码的URL
//    private static final String URL_GET_CODE = "http://101.102.37.61:50206/todzda/ssologin/oauth2/auth?response_type=code";
    //获取访问令牌
//    private static final String URL_GET_TOKEN = "http://101.102.37.61:50206/todzda/ssologin/oauth2/token";
    //获取用户信息
//    private static final String URL_GET_USER = "http://101.102.37.61:50206/yyzcservice/account/getAccountInfo";
    private static final String URL_GET_USER = systemConfigMgr.getConfigString("ywxt.zhpt");

    public static void main(String[] args) {
        String data = "SuJLdjpR4hEe/gLcK7JhAl0u3Rc/U7Mgso0reKkOEwc2WtJE4bO%2BxrgPxEmgHPomx9Hq8hsHCbMw7dtAap8eGHNDwRFwt6hrdC5iiX3qfAmmN0YCEPD7KEFgTAdFKc5wsRWKbRN7VXkdCTh0yaJ06VPS2GWj7hiz1c5J/FqjjPjKu%2BwQhkDC8A==";
        logger.info("data = " + data);
        try {
            data = URLDecoder.decode(data, StandardCharsets.UTF_8.name());
            logger.info("解析后data1 = " + data);
            data = URLEncoder.encode(data, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        logger.info("解析后data2 = " + data);
        Map<String, String> header = new HashMap<>();
//            header.put("Content-Type", "application/json;chartset=UTF-8");
        HashMap<String, String> stringHashMap = new HashMap<>();
        stringHashMap.put("data", data);
        stringHashMap.put("appId", CLIENT_ID);

        String data2 = BasicJsonUtil.getJsonFromMap(stringHashMap);
        logger.info("请求参数 = " + data2);
//            String getuser = doPost(URL_GET_USER, stringHashMap, header);
//        String getuser = HttpPost.sendPost("http://127.0.0.1:8080/netsmart/singlelogin/SingleLoginController/postDemo", data2);
//        System.out.println("getuser = " + getuser);
    }


    /**
     * 回调地址，通过此接口获取授权码
     *
     * @return
     */
    @RequestMapping(value = {"/getData"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public void getData(HttpServletRequest request, HttpServletResponse response) {

        logger.info("---单点登录---");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        HttpServletRequest request1 = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ip = request1.getServerName();
        int port = request1.getServerPort();
        String redirectUrl = "http://" + ip + ":" + port + "/login-form.jsp";
        String errmsg = "";


        String data = request.getParameter("data");

        if (BasicStringUtil.isNotNullString(data)) {
            logger.info("接收原data = " + data);
            try {
                data = URLEncoder.encode(data, StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            logger.info("处理后data = " + data);

            HashMap<String, String> stringHashMap = new HashMap<>();
            stringHashMap.put("data", data);
            stringHashMap.put("appId", CLIENT_ID);

            String data2 = BasicJsonUtil.getJsonFromMap(stringHashMap);
//            String getuser = doPost(URL_GET_USER, stringHashMap, header);
//            String getuser = netsmart.shanghai.util.HttpPost.sendPost(URL_GET_USER, data2);

            logger.info("请求json = " + data2);

            String getuser = HttpPostUtil.sendPost(URL_GET_USER, data2);
            if (BasicStringUtil.isNotNullString(getuser)) {
                JSONObject jsonUser = JSONObject.fromObject(getuser);
                if ("200".equals(String.valueOf(jsonUser.get("code")))) {
                    logger.info("获取用户信息成功");
                    JSONObject userObject = JSONObject.fromObject(jsonUser.get("userInfo"));
                    if (!ObjectUtils.isEmpty(userObject)) {
                        String user = String.valueOf(userObject.get("account"));
                        String userName = String.valueOf(userObject.get("userName"));
                        logger.info("得到用户信息account：" + user + ",    userName:" + userName);
                        //通过业务用户信息，获取档案系统对于的账号密码
                        //假设获取的账号密码如下
                        logger.info("—————数据签名验证——————");
                        Map<String, String> userMap = dbTran.getSelectSQLFieldMap("select * from users where name='" + user + "'");
                        String b64SignedData = String.valueOf(userMap.get("SIGN_DATA"));
                        Map<String, String> reqMap = new HashMap<>();
                        Map<String, String> reqJsonMap = new HashMap<>();
                        Map<String, String> resMap = new HashMap<>();
                        List RESOURCES = dbTran.ExecuteSelectAllSQL2List("select * from resources_groups where GROUP_ID in (select GROUP_ID from groups_users where USER_ID= '" + userMap.get("ID") + "')");

                        reqJsonMap.put("NAME", userMap.get("NAME"));
                        reqJsonMap.put("USERNAME", userMap.get("USERNAME"));
                        reqJsonMap.put("BRANCH_CODE", userMap.get("BRANCH_CODE"));
                        reqJsonMap.put("RESOURCES", String.valueOf(RESOURCES.size()));

                        logger.info("用户数据验签开始处理，账号：    " + userMap.get("NAME") + ",名称：     " + userMap.get("USERNAME") + ",机构编码：  " + userMap.get("BRANCH_CODE"));

                        String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);
                        b64OriginData = signEtl.stringToBase64(b64OriginData);

                        reqMap.put("b64OriginData", b64OriginData);
                        reqMap.put("certAlias", certAlias);
                        reqMap.put("serviceName", "default");
                        reqMap.put("b64SignedData", b64SignedData);


                        logger.info("数据验签请求参数 = " + reqMap);

                        String resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                        resMap = BasicJsonUtil.getMapFromJson(resJson);
                        if ("0".equals(resMap.get("errorCode"))) {
                            logger.info("验签成功");
                            LoginUtil loginUtil = new LoginUtil();
                            if (loginUtil.AutoLogin(request, user, true)) {
                                logger.info("登录成功 = " + userName);
                                redirectUrl = "http://" + ip + ":" + port + "/index.jsp";
                            } else {
                                errmsg = "登录失败 = " + loginUtil.getMessage();
                                logger.error(errmsg);
                            }
                        } else {
                            errmsg = "验签失败,用户或岗位权限信息被篡改," + resMap.get("message");
                            logger.error(errmsg);
                        }

                    } else {
                        errmsg = "用户信息解析失败，请检查： " + jsonUser.get("userInfo");
                        logger.error(errmsg);
                    }

                } else {
                    errmsg = "调用获取业务用户接口失败，请检查：" + getuser;
                    logger.error(errmsg);
                }
            } else {
                errmsg = "业务用户接口返回结果为空，请检查";
                logger.error(errmsg);
            }

        } else {
            errmsg = "业务传递data为空，请检查";
            logger.error(errmsg);
        }

        try {
            errmsg = URLEncoder.encode(errmsg, "UTF-8");
            redirectUrl = redirectUrl + "?errmsg=" + errmsg;
            logger.info("redirectUrl = " + redirectUrl);
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }

//        return "redirect:" + redirectUrl;
    }


    @RequestMapping(value = {"/postDemo"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public void postDemo(HttpServletRequest request, HttpServletResponse response) {
        HttpServletRequest request1 = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String ip = request1.getServerName();
        int port = request1.getServerPort();
        String redirectUrl = "http://" + ip + ":" + port + "/login-form.jsp";
        LoginUtil loginUtil = new LoginUtil();
        if (loginUtil.AutoLogin(request, "hx", true)) {
            logger.info("登录成功");
            redirectUrl = "http://" + ip + ":" + port + "/index.jsp";
        } else {
            logger.error("登录失败 = " + loginUtil.getMessage());
        }

        try {
            response.sendRedirect(redirectUrl);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * post获取传参
     */
    public String getStringParameters(HttpServletRequest request) {
        String jo = null;
        try {
            StringBuilder requestBody = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                requestBody.append(line);
            }
            reader.close();

            // 现在可以使用requestBodyString变量来处理请求体内容
            jo = requestBody.toString();
        } catch (Exception var6) {
            var6.printStackTrace();
        }
        return jo;
    }


}
