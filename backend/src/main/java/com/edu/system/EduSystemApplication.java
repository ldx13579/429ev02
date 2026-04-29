package com.edu.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.edu.system.mapper")
public class EduSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(EduSystemApplication.class, args);
    }
}
