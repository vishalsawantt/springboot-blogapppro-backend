package com.blogapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class BlogAppProApplication {

	public static void main(String[] args) {
		SpringApplication.run(BlogAppProApplication.class, args);
	}
}
