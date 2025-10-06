package com.kgt.crypto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.kgt.crypto")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}