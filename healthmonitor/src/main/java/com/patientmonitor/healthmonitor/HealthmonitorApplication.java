package com.patientmonitor.healthmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealthmonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthmonitorApplication.class, args);
	}

}
