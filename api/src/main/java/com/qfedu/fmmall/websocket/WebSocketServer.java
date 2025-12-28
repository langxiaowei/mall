package com.qfedu.fmmall.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/webSocket/{oid}")  //声明WebSocket 端点路径
public class WebSocketServer {
    //多线程安全的 HashMap，常用于保存连接、会话等共享数据
    //用来存储：sessionMap.put(orderId,session); 也就是说，sessionMap 就是一张“连接管理表”。
    private static ConcurrentHashMap<String,Session> sessionMap = new ConcurrentHashMap<>();

    /**前端发送请求建立websocket连接，就会执行@OnOpen方法**/
    @OnOpen
    //表示一个 WebSocket 连接，会话对象（可用于发送消息）  这是 每个客户端 WebSocket 连接的会话对象，由 Java WebSocket API 自动传入
    public void open(@PathParam("oid") String orderId, Session session){
        sessionMap.put(orderId,session);
    }

    /**前端关闭页面或者主动关闭websocket连接，都会执行close**/
    @OnClose
    public void close(@PathParam("oid") String orderId){
        sessionMap.remove(orderId);
    }

    public static void sendMsg(String orderId,String msg){
        try {
            Session session = sessionMap.get(orderId);
            //每个 WebSocket 连接都有一个 Session 实例，它代表 “服务器与某个客户端之间的连接会话”。
            //想要通过这条连接发消息，就得先从 Session 里拿到一个能“发消息的通道”。
            session.getBasicRemote().sendText(msg);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
