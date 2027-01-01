package com.bolsin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AppDeControleFincanceiroApplication {

	public static void main(String[] args) {
		SpringApplication.run(AppDeControleFincanceiroApplication.class, args);
	}

}
