package com.aijavamentor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiJavaMentorApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiJavaMentorApplication.class, args);
    }

}
