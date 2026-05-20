package com.aijavamentor;

import org.springframework.boot.SpringApplication;

public class TestAiJavaMentorApplication {

    public static void main(String[] args) {
        SpringApplication.from(AiJavaMentorApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
