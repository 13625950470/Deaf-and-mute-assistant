package com.hip.langchain4jdemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.hip.langchain4jdemo.mapper")
@SpringBootApplication
public class LangChain4jDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(LangChain4jDemoApplication.class, args);
    }
}