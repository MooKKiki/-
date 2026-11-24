package com.hmlab.ensp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EnspApplication {
    public static void main(String[] args) { SpringApplication.run(EnspApplication.class, args); }
}
