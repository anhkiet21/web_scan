package com.project.webscanvuln;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class WebscanvulnApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebscanvulnApplication.class, args);
	}

}
