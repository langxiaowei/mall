package com.qfedu.order.exception;

import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 处理 @Valid 校验错误
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Map<String, Object> handleValidationException(Exception ex) {
        String msg = "参数错误";

        if (ex instanceof MethodArgumentNotValidException) {
            msg = ((MethodArgumentNotValidException) ex)
                    .getBindingResult().getFieldError().getDefaultMessage();
        } else if (ex instanceof BindException) {
            msg = ((BindException) ex).getBindingResult().getFieldError().getDefaultMessage();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 400);
        result.put("msg", msg);
        return result;
    }

    // 处理其他异常（兜底）
    @ExceptionHandler(Exception.class)
    public Map<String, Object> handleException(Exception ex) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 500);
        result.put("msg", ex.getMessage());
        return result;
    }

    @ExceptionHandler(IllegalStateException.class)
    public Map<String,Object> handleIllegalState(IllegalStateException ex){
        Map<String,Object> r = new HashMap<>();
        r.put("code", 409);
        r.put("msg", ex.getMessage());
        return r;
    }
}