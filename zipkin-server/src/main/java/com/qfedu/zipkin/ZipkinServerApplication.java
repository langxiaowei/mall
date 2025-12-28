package com.qfedu.zipkin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import zipkin2.server.internal.EnableZipkinServer;

@SpringBootApplication
@EnableZipkinServer
//启动 zipkin-server（9411），在各微服务开启 Sleuth + Zipkin 上报，然后就能在 Zipkin UI 中查看每次请求穿过哪些服务、每段耗时多少、哪里出问题。
public class ZipkinServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZipkinServerApplication.class, args);
    }

}
