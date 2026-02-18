package com.exam.online;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * OnlineExamSystemApplication - Main Spring Boot Application
 * Entry point for the Online Examination System
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class OnlineExamSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineExamSystemApplication.class, args);
    }
}
