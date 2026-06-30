package com.apexclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.Map;

@SpringBootApplication
@EnableScheduling
public class ApexClientApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ApexClientApplication.class);
        app.setDefaultProperties(Map.of(
                "server.port", "5400",
                "spring.jpa.open-in-view", "false"
        ));
        app.run(args);
    }
}
