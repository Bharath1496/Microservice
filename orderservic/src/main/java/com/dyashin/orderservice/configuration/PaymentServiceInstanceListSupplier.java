package com.dyashin.orderservice.configuration;

import java.util.Arrays;
import java.util.List;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;

import reactor.core.publisher.Flux;

public class PaymentServiceInstanceListSupplier implements ServiceInstanceListSupplier {
	
	private String serviceId;
	

	public PaymentServiceInstanceListSupplier(String serviceId) {
		this.serviceId=serviceId;
	}

	@Override
	public Flux<List<ServiceInstance>> get() {
		return Flux.just(Arrays
		        .asList(new DefaultServiceInstance(serviceId + "1", serviceId, "localhost", 8083, false),
		            new DefaultServiceInstance(serviceId + "2", serviceId, "localhost", 9093, false)));
	}

	@Override
	public String getServiceId() {
		return serviceId;
	}

}
