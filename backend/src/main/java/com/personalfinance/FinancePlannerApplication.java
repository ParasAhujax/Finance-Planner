package com.personalfinance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Starts the Finance Planner API and enables background jobs. */
@SpringBootApplication
@EnableScheduling
public class FinancePlannerApplication {

    /** Boots the Spring application. */
    public static void main(String[] args) {
        SpringApplication.run(FinancePlannerApplication.class, args);
    }
}
