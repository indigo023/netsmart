package netsmart.controller;

import net.sf.json.JSONObject;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/netsmart/controller/webSocket/{wsId}")
public class WebSocket {
    public static Map<String, WebSocket> clients = new ConcurrentHashMap<>();

    public Session session;

    private String wsId;

    @OnClose
    public void onClose() throws IOException {
        System.out.println("====================================");
        System.out.println("清空");
        clients.remove(this.wsId);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
        System.out.println("====================================");
        System.out.println("错误");
    }

    @OnMessage
    public void onMessage(String send) throws IOException {
        System.out.println("=============================");
        System.out.println(send);
        JSONObject json = JSONObject.fromObject(send);
        System.out.println("json" + json);
        for (WebSocket item : clients.values())
            item.session.getAsyncRemote().sendText(json.toString());
    }

    @OnOpen
    public void onOpen(@PathParam("wsId") String wsId, Session session) throws IOException {
        this.wsId = wsId;
        this.session = session;
        clients.put(wsId, this);
        System.out.println("=============================");
        System.out.println(String.valueOf(wsId) + "连接成功");
        System.out.println("clients:"+clients);
    }
}
