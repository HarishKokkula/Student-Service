package com.k8s.student_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@Slf4j
public class StudentServiceApplication {

	public static void main(String[] args) {
		log.info("Starting Student Service");
		SpringApplication.run(StudentServiceApplication.class, args);
	}
}
