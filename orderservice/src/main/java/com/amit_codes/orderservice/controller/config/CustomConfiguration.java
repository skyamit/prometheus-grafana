package com.amit_codes.orderservice.controller.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class CustomConfiguration {

    @Bean
    public RestTemplate getTemplate() {
        return new RestTemplate();
    }
}
