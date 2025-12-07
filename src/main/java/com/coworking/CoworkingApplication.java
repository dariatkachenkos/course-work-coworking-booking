package com.coworking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Головний клас системи керування бронюванням коворкінгу.
 */
@SpringBootApplication
public class CoworkingApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CoworkingApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  Coworking Booking System запущено!");
        System.out.println("  API: http://localhost:8080");
        System.out.println("  H2 Console: http://localhost:8080/h2-console");
        System.out.println("==============================================");
    }
}
