package com.shree;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableDiscoveryClient
// Airline and Aircraft both use @CreatedDate/@LastModifiedDate, but nothing
// in this project previously enabled JPA auditing - meaning those columns
// were never actually being populated, and since they're declared
// nullable=false, every save was on track to fail with a NOT NULL
// constraint violation. This annotation is what actually activates them.
@EnableJpaAuditing
public class AirlineCoreServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AirlineCoreServiceApplication.class, args);
	}

}
