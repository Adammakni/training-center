package com.iit.trainingcenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrainingCenterApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrainingCenterApplication.class, args);
    }
}
