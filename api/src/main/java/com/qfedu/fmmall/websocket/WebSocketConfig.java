package com.qfedu.fmmall.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
//它是 WebSocket 的“适配器”，专门负责扫描并注册所有带 @ServerEndpoint 注解的类（比如你的 WebSocketServer）。
//没有它的话，Spring 启动时不会自动识别 WebSocket 端点。所以这段其实是在 激活 WebSocket 功能。
public class WebSocketConfig {

    @Bean
    public ServerEndpointExporter getServerEndpointExporter(){
        return new ServerEndpointExporter();
    }

}
