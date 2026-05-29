package com.school.ask.common.result;

import com.school.ask.common.annotations.NoWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice(basePackages = "com.school.ask.controller")
@RequiredArgsConstructor
public class ResponseAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 跳过 @NoWrapper 标注的方法
        if (returnType.hasMethodAnnotation(NoWrapper.class)) {
            return false;
        }
        return returnType.getContainingClass().getPackageName().startsWith("com.school.ask.controller");
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // 跳过 @NoWrapper 标注的方法
        if (returnType.hasMethodAnnotation(NoWrapper.class)) {
            return body;
        }
        // 已经是 Result 类型的不再包装
        if (body instanceof Result) {
            return body;
        }
        // String 类型需要手动序列化，否则会报 ClassCastException
        if (body instanceof String) {
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            try {
                return objectMapper.writeValueAsString(Result.ok(body));
            } catch (Exception e) {
                return body;
            }
        }
        return Result.ok(body);
    }
}
