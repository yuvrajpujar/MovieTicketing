package com.movieticketing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MovieTicketingApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieTicketingApplication.class, args);
	}

}