package com.dyashin.paymentservice.configuration;

import java.util.Arrays;
import java.util.List;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;

import reactor.core.publisher.Flux;

public class InventoryServiceInstanceListSupplier implements ServiceInstanceListSupplier {
	
	private String serviceId;
	
	public InventoryServiceInstanceListSupplier(String serviceID) {
		this.serviceId=serviceID;
		
	}

	@Override
	public Flux<List<ServiceInstance>> get() {
		 return Flux.just(Arrays
			        .asList(new DefaultServiceInstance(serviceId + "1", serviceId, "localhost", 8082, false),
			            new DefaultServiceInstance(serviceId + "2", serviceId, "localhost", 9092, false)));
	}

	@Override
	public String getServiceId() {
		return serviceId;
	}

}
