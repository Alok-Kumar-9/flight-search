package com.demo.flight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Flight Search System.
 *
 * <p>Spring Boot application entry point with scheduling enabled for automatic schedule generation.
 *
 * @author Flight System
 * @version 1.0
 */
@SpringBootApplication
@EnableScheduling
public class SearchApplication {

  public static void main(String[] args) {
    SpringApplication.run(SearchApplication.class, args);
  }
}
