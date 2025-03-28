package netsmart.layim;

import database.DBExecuteMgr;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value="/netsmart/layim/LayimController")
public class LayimController {


	@RequestMapping(value="/init", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String init (HttpServletRequest request)
	{
		// 做简化版，一个朋友表

		Map<String, Object> res = new HashMap<String, Object>();
		res.put("code", 0);
		res.put("msg", "");
		Map<String, Object> data = new HashMap<String, Object>();
		res.put("data", data);
		
		// 个人数据
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		String sql = "SELECT id, username, 'online' as status, memo as sign, head_img as avatar from users where name = '"+userCode+"' ";
		Map<String, String> mine = (Map<String, String>) DBExecuteMgr.ExecuteSelectSQL2ListWithCase(sql, -1, -1).get(0);
		data.put("mine", mine);

		// TODO 做简化版，去PL/SQL中为每个人初始一条固定的朋友分组，暂不开放组的操作功能   id groupname owner
//		insert into im_group (id, group_name, owner, order_no) (select S_IM_GROUP.NEXTVAL, '我的好友', id, 0 from users)
		// 好友分组列表
		String userId = mine.get("id");
		if (!DBExecuteMgr.isExistsData("SELECT * FROM IM_GROUP WHERE OWNER="+userId)) {
			DBExecuteMgr.ExecuteUpdateOnlyoneSQL("INSERT INTO IM_GROUP (ID, GROUP_NAME, OWNER) VALUES ((SELECT MAX(ID)+1 FROM IM_GROUP A), '我的好友', "+userId+") ");
		}
		

		Map<String, Object> friend1 = (Map<String, Object>) DBExecuteMgr.ExecuteSelectSQL2ListWithCase("SELECT id, group_name as groupname FROM IM_GROUP WHERE OWNER="+userId, -1, -1).get(0);
		// TODO 默认所有人都互为好友
		DBExecuteMgr.ExecuteUpdateSQL("DELETE FROM IM_FRIEND WHERE GROUP_ID = "+friend1.get("id"));
		DBExecuteMgr.ExecuteUpdateSQL("INSERT INTO IM_FRIEND (ID, GROUP_ID, FLAG) (SELECT ID, "+friend1.get("id")+", 1 FROM USERS)");
		
		List<Map<String, Object>> friend = new ArrayList<Map<String, Object>>();
		friend1.put("list", DBExecuteMgr.ExecuteSelectSQL2ListWithCase("SELECT id, username, memo as sign, head_img as avatar from users where id in (SELECT ID FROM IM_FRIEND WHERE FLAG=1 AND GROUP_ID="+friend1.get("id")+") ", -1, -1));
		friend.add(friend1);
		data.put("friend", friend);

		return JSONObject.fromObject(res).toString();
	}

	
	@RequestMapping(value="/isOnline", produces="text/html;charset=UTF-8")
	@ResponseBody
	public String isOnline (HttpServletRequest request) {
		String userId = request.getParameter("userId");
		return WebSocket.getClients().containsKey(userId) + "";
	}
	
	@RequestMapping(value="/editSign", produces="text/html;charset=UTF-8")
	@ResponseBody
	public String editSign (HttpServletRequest request) {
		String userId = request.getParameter("userId");
		String sign = request.getParameter("sign");
		return DBExecuteMgr.ExecuteUpdateOnlyoneSQL("UPDATE USERS SET MEMO='"+sign+"' WHERE ID="+userId) + "";
	}
	
	
}
