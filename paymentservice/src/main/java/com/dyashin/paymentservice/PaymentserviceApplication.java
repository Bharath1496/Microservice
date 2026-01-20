package com.dyashin.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.reactive.function.client.WebClient;


@EnableFeignClients

@SpringBootApplication(
    scanBasePackages = {
        "com.dyashin.paymentservice",
        "com.dyashin.baselayer"  
    }
)
@EnableJpaRepositories(basePackages = {
    "com.dyashin.paymentservice.repository",
    "com.dyashin.baselayer.repository"  
})
@EntityScan(basePackages = {
    "com.dyashin.baselayer.entity"  
})
public class PaymentserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentserviceApplication.class, args);
	}
	
	@Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder.build();
    }


}
