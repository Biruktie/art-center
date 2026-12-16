package com.artcenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the ArtCenter modular monolithic backend.
 */
@SpringBootApplication
@EnableScheduling
public class ArtCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArtCenterApplication.class, args);
    }
}
