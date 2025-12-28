package com.qfedu.api.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qfedu.api.service.UserLoginService;
import com.qfedu.api.service.feign.UserCheckClient;
import com.qfedu.fmmall.beans.Users;
import com.qfedu.fmmall.utils.MD5Utils;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.fmmall.vo.ResultVO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserLoginServiceImpl implements UserLoginService {

    @Autowired
    private UserCheckClient userCheckClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    // ✅ 和网关 AuthFilter 使用同一把密钥（在 application.yml 配置：jwt.secret: yourSecret）
    @Value("${jwt.secret}")
    private String secret;

    // 可调整：2 小时有效
    private static final long TOKEN_TTL_MILLIS = 2 * 60 * 60 * 1000L;

    @Override
    public ResultVO checkLogin(String name, String pwd) {
        // 1) 查用户
        Users user = userCheckClient.check(name);
        if (user == null) {
            return new ResultVO(ResStatus.NO, "login fail: user not found", null);
        }

        // 2) 校验密码
        String md5Pwd = MD5Utils.md5(pwd);
        if (!md5Pwd.equals(user.getPassword())) {
            return new ResultVO(ResStatus.NO, "login fail: wrong password", null);
        }

        // 3) 生成 JWT（带过期），用 userId 作为受信身份来源，供网关解析并透传
        String token = Jwts.builder()
                .claim("userId", user.getUserId()) // 向 payload（载荷）中添加自定义信息，比如用户 id、角色等
//              .claim("userId", user.getUserId())
//              .claim("userName", user.getUserName())
//              .claim("role", user.getRole())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_TTL_MILLIS))
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact(); //最终序列化成一串字符串（完整的 token）


        // 4) 可选：把用户信息按 token 做缓存（TTL 与 token 保持一致即可）
        try {
            String userInfo = objectMapper.writeValueAsString(user);
            stringRedisTemplate.boundValueOps(token).set(userInfo, TOKEN_TTL_MILLIS, TimeUnit.MILLISECONDS);
        } catch (JsonProcessingException e) {
            // 失败不影响登录流程
        }

        // 5) 返回统一结构：code/msg/data，data 里放 token 和 user
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return new ResultVO(ResStatus.OK, "login success", data);
    }
}

/*
{
  "code": xxx,
  "msg": "Login success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9....",
    "user": {
      "userId": 10001,
      "userName": "张三",
      ...
    }
  }
}
 */