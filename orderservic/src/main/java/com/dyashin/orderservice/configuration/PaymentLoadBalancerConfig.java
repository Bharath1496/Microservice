package com.dyashin.orderservice.configuration;

import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentLoadBalancerConfig {

	@Bean
	public ServiceInstanceListSupplier listSupplierForPayment() {
		return new PaymentServiceInstanceListSupplier("paymentservice");
	}
}
