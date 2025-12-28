package com.qfedu.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;
import org.springframework.cloud.openfeign.EnableFeignClients;
import tk.mybatis.spring.annotation.MapperScan;

@SpringBootApplication  //只要是 Spring Boot 启动类，必须有且只有一个 @SpringBootApplication。
@EnableEurekaClient  //让当前微服务注册到 Eureka 注册中心 上。
@EnableDiscoveryClient //允许该服务从注册中心“发现”别的服务。
@EnableFeignClients   //开启 Feign 功能，让你能使用 @FeignClient 去远程调用其它服务
@EnableHystrix  //如果你在 Feign 调用时定义了 fallback（例如 UserCheckClientFallback），那就必须加。
@MapperScan("com.qfedu.order.dao") //让 Spring Boot 自动找到 MyBatis 的 Mapper 接口，并把它们注册成 Bean。
public class OrderAddApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderAddApplication.class, args);
    }

}
