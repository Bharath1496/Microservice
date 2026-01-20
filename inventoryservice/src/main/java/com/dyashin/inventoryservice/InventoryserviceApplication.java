package com.dyashin.inventoryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication(scanBasePackages = {"com.dyashin.inventoryservice", "com.dyashin.baselayer"})
@ComponentScan(basePackages = {"com.dyashin.inventoryservice", "com.dyashin.baselayer"})

@EnableScheduling
public class InventoryserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryserviceApplication.class, args);
	}
	
	@Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder.build();
    }

}
