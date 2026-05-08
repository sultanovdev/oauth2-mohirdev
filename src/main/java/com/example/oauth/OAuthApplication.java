package com.example.oauth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class OAuthApplication {

    public static void main(String[] args) {
        log.info("Starting OAuth application");
        SpringApplication.run(OAuthApplication.class, args);
    }
}
