package com.annapetrova.aibusinessdocs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class AiBusinessDocsApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiBusinessDocsApplication.class, args);
	}

}
