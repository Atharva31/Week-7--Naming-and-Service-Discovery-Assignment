package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;

@SpringBootApplication
@EnableEurekaClient
@RestController
public class ServiceApp {

    private static AtomicLong counter = new AtomicLong(0);

    @Value("${server.port}")
    private String serverPort;

    @GetMapping("/hello")
    public String hello() {
        long count = counter.incrementAndGet();
        return String.format("Hello from Service! Port: %s, Request #%d", serverPort, count);
    }

    public static void main(String[] args) {
        SpringApplication.run(ServiceApp.class, args);
    }
}
