package hr.tvz.security.owaspdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Glavna Spring Boot aplikacija za demonstraciju OWASP Top 10 2025 ranjivosti:
 * - A09:2025 Logging & Alerting Failures
 * - A10:2025 Mishandling of Exceptional Conditions
 * 
 * Aplikacija sadrži dvije varijante kontrolera:
 * 1. Vulnerable (loše prakse) - /api/vulnerable/*
 * 2. Secure (dobre prakse) - /api/secure/*
 */
@SpringBootApplication
public class OwaspDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OwaspDemoApplication.class, args);
    }

}
