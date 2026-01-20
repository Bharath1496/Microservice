package com.dyashin.paymentservice.configuration;

import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class InventoryLoadBalancerConfig {


	@Bean
	public ServiceInstanceListSupplier listSupplierForInventory() {
		return new InventoryServiceInstanceListSupplier("INVENTORYSERVICE");
	}
}
