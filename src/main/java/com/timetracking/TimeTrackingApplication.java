package com.timetracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * Główna klasa aplikacji Spring Boot
 * @SpringBootApplication - to "magiczna" adnotacja, która łączy w sobie:
 *              @Configuration - mówi Springowi, że klasa zawiera konfigurację
 *              @EnableAutoConfiguration - automatycznie konfiguruje komponenty na podstawie zależności
 *              @ComponentScan - skanuje pakiet w poszukiwaniu komponentów Spring
 */
@SpringBootApplication
public class TimeTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimeTrackingApplication.class, args);
    }
}