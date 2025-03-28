package netsmart.layim;

import basic.BasicStringUtil;
import net.sf.json.JSONObject;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/webSocket/{userid}")
public class WebSocket {

	private static int onlineCount = 0;
	private static Map<String, WebSocket> clients = new ConcurrentHashMap<String, WebSocket>();

	private Session session;
	private String userid;

	@OnOpen
	public void onOpen(@PathParam("userid") String userid, Session session) throws IOException {

		this.userid = userid;
		this.session = session;

		addOnlineCount();

		clients.put(userid, this);

		System.out.println("=============================");
		System.out.println(userid + "连接成功");
	}

	@OnClose
	public void onClose() throws IOException {

		clients.remove(userid);
		subOnlineCount();
	}


	@OnMessage
	public void onMessage(String send) {

		System.out.println("=============================");
		System.out.println(send);

		JSONObject json = JSONObject.fromObject(send);

		String contentA = json.get("mine").toString();
		String contentB = json.get("to").toString();

		if (BasicStringUtil.isNotNullString(contentB)) {

			JSONObject B1 = JSONObject.fromObject(contentB);
			WebSocket toWS = clients.get(B1.get("id"));

			if (toWS != null && toWS.session.isOpen()) {
				toWS.session.getAsyncRemote().sendText(contentA);

			} else {

				B1.put("content", "我现在不在线，请通过其他方式联系，或者稍后再联系!");
				B1.put("online", false);
				contentB = B1.toString();

				toWS = clients.get(JSONObject.fromObject(contentA).get("id"));
				toWS.session.getAsyncRemote().sendText(contentB);
			}

		} else {
			// 发给所有人
			for (WebSocket item : clients.values()) {
				item.session.getAsyncRemote().sendText(json.get("from").toString());
			}
		}

	}

	@OnError
	public void onError(Session session, Throwable error) {
		error.printStackTrace();
		System.out.println("====================================");
		System.out.println("错误");

	}

	public synchronized void send(String content) {
		session.getAsyncRemote().sendText(content);
	}

//	public static synchronized int getOnlineCount() {
//		return onlineCount;
//	}

	public static synchronized void addOnlineCount() {
		WebSocket.onlineCount++;
	}

	public static synchronized void subOnlineCount() {
		WebSocket.onlineCount--;
	}

	public static synchronized Map<String, WebSocket> getClients() {
		return clients;
	}
}
