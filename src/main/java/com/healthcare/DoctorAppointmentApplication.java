package com.healthcare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DoctorAppointmentApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DoctorAppointmentApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("🏥 Doctor Appointment System Started!");
        System.out.println("========================================");
        System.out.println("📍 Application URL: http://localhost:8080");
        System.out.println("🗄️  H2 Console: http://localhost:8080/h2-console");
        System.out.println("========================================\n");
    }
}
