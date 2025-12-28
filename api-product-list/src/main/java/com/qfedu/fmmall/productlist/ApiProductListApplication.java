package com.qfedu.fmmall.productlist;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

@SpringBootApplication
@EnableEurekaClient
@MapperScan("com.qfedu.fmmall.productlist.dao")
public class ApiProductListApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiProductListApplication.class, args);
    }
}