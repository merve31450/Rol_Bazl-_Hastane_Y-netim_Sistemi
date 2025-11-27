package com.backend.hastane;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.backend.hastane")
public class HastaneApplication {
    public static void main(String[] args) {
        SpringApplication.run(HastaneApplication.class, args);
    }
}
