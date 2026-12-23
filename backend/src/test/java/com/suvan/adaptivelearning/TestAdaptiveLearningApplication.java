package com.suvan.adaptivelearning;

import org.springframework.boot.SpringApplication;

public class TestAdaptiveLearningApplication {

	public static void main(String[] args) {
		SpringApplication.from(AdaptiveLearningApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
