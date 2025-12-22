package com.cdac.freelancer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableMongoAuditing
@SpringBootApplication
public class FreelancerPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(FreelancerPortalApplication.class, args);
    }
}
