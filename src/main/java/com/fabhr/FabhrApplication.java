package com.fabhr;

import com.fabhr.resumebuilder.config.AiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiProperties.class)
public class FabhrApplication {

    public static void main(String[] args) {
        SpringApplication.run(FabhrApplication.class, args);
    }
}
