package com.suvan.adaptivelearning;

import org.springframework.boot.SpringApplication;

public class TestAdaptiveLearningApplication {

	static void main(String[] args) {
		SpringApplication.from(AdaptiveLearningApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
