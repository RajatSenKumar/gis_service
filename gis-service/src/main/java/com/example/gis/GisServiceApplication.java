package com.example.gis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class GisServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(GisServiceApplication.class, args);
		log.info("GIS Service Application started successfully on port 8080");
	}
}
