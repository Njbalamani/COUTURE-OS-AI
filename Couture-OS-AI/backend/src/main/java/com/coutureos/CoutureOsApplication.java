package com.coutureos;

import com.coutureos.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class CoutureOsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoutureOsApplication.class, args);
    }
}
