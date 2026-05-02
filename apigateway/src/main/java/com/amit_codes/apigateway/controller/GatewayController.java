package com.amit_codes.apigateway.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
public class GatewayController {

    private final RestTemplate restTemplate;

    public GatewayController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/user/{id}")
    public String getUser(@PathVariable String id) {
        return restTemplate.getForObject(
                "http://user-service:8081/user/" + id,
                String.class
        );
    }

    @PostMapping("/order")
    public String createOrder(@RequestBody String request) {
        return restTemplate.postForObject(
                "http://order-service:8082/order",
                request,
                String.class
        );
    }
}