package com.timetracking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    // simple test controller that will respond to requests at the root URL
    @GetMapping("/")
    public String testEndpoint() {
        return "Time Tracking API is running!";
    }
}