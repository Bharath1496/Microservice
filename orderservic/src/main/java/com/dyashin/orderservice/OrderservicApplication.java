package com.dyashin.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.orderservice.configuration.InventoryLoadBalancerConfig;
import com.dyashin.orderservice.configuration.PaymentLoadBalancerConfig;

@SpringBootApplication
@LoadBalancerClients({
    @LoadBalancerClient(name = "INVENTORYSERVICE", configuration = InventoryLoadBalancerConfig.class),
    @LoadBalancerClient(name = "PAYMENTSERVICE", configuration = PaymentLoadBalancerConfig.class)
})
public class OrderservicApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderservicApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}

