package com.ph.phapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PHAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(PHAppApplication.class, args);
	}

}
