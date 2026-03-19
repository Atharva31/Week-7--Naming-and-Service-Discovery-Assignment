package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Random;

@SpringBootApplication
@EnableEurekaClient
@RestController
public class ClientApp {

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    private Random random = new Random();

    @GetMapping("/discover")
    public String discover() {
        List<ServiceInstance> instances = discoveryClient.getInstances("my-service");
        StringBuilder result = new StringBuilder("Found " + instances.size() + " instances:\n");
        for (ServiceInstance inst : instances) {
            result.append("  - ").append(inst.getInstanceId())
                  .append(" at ").append(inst.getHost())
                  .append(":").append(inst.getPort()).append("\n");
        }
        return result.toString();
    }

    @GetMapping("/call")
    public String callService() {
        List<ServiceInstance> instances = discoveryClient.getInstances("my-service");
        if (instances.isEmpty()) {
            return "No service instances available!";
        }

        ServiceInstance instance = instances.get(random.nextInt(instances.size()));
        String url = "http://" + instance.getHost() + ":" + instance.getPort() + "/hello";

        try {
            String response = restTemplate.getForObject(url, String.class);
            return "Called " + instance.getInstanceId() + ":\n" + response;
        } catch (Exception e) {
            return "Error calling service: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(ClientApp.class, args);
    }
}
