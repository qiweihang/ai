package com.school.ask;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.school.api")
@MapperScan("com.school.ask.mapper")
public class AskApplication {

    public static void main(String[] args) {
        SpringApplication.run(AskApplication.class, args);
        System.out.println("ask启动成功");
    }
}
