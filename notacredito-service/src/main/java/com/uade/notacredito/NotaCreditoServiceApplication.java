package com.uade.notacredito;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class NotaCreditoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotaCreditoServiceApplication.class, args);
    }
}

