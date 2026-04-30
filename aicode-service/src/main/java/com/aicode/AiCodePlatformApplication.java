package com.aicode;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.aicode.mapper")
public class AiCodePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodePlatformApplication.class, args);
    }

}
