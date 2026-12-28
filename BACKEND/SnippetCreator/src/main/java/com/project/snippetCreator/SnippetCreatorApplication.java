package com.project.snippetCreator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SnippetCreatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(SnippetCreatorApplication.class, args);
		System.out.println("Snippet creator started");
	}

}
