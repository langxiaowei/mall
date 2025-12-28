package com.qfedu.fmmall.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ObjectMapper getObjectMapper(){
        return new ObjectMapper();
    }

}

/*
@Bean
public ObjectMapper getObjectMapper() {
    // 1️⃣ 创建 ObjectMapper 对象
    ObjectMapper mapper = new ObjectMapper();

    // 2️⃣ 可选配置（如果你想控制 JSON 格式）
    // 比如：日期格式、空值处理、缩进输出、字段命名策略等
    mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // 不序列化为 null 的字段
    mapper.enable(SerializationFeature.INDENT_OUTPUT); // 输出 JSON 时自动换行、缩进
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // 忽略未知属性

    // 3️⃣ 返回这个对象（交给 Spring 管理）
    return mapper;
}
 */

/*
把 Java 对象 → 转成 JSON 字符串
User user = new User("张三", 25);
String json = new ObjectMapper().writeValueAsString(user);
System.out.println(json);

把 JSON 字符串 → 转回 Java 对象
String json = "{\"name\":\"张三\",\"age\":25}";
User user = new ObjectMapper().readValue(json, User.class);
System.out.println(user.getName()); // 张三

 */