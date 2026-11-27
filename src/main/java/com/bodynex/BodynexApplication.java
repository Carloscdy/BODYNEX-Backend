package com.bodynex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BodynexApplication {
    public static void main(String[] args) {
        SpringApplication.run(BodynexApplication.class, args);
    }
}
