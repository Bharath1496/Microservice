package com.dyashin.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication(scanBasePackages = {"com.dyashin.orderservice", "com.dyashin.baselayer"})
@ComponentScan(basePackages = {"com.dyashin.orderservice", "com.dyashin.baselayer"})

public class OrderservicApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderservicApplication.class, args);
	}

	@Bean
	RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Bean
	WebClient webClient(WebClient.Builder builder) {
		return builder.build();
	}
}
