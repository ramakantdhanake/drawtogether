package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DrawTogetherApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrawTogetherApplication.class, args);
		System.out.println("✅ DrawTogether backend running on http://localhost:3001");
	}

}
