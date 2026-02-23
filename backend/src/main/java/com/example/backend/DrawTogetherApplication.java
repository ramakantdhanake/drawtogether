package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.backend", "com.drawtogether"})
public class DrawTogetherApplication {

	public static void main(String[] args) {
		SpringApplication.run(DrawTogetherApplication.class, args);
		System.out.println("✅ DrawTogether backend running on http://localhost:3001");
	}

}
