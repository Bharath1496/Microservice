package com.dyashin.grafana;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import de.codecentric.boot.admin.server.config.EnableAdminServer;

@SpringBootApplication
@EnableAdminServer
public class GrafanamonitoringApplication {

	public static void main(String[] args) {
		SpringApplication.run(GrafanamonitoringApplication.class, args);
	}

}
