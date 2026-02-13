package com.system_sales_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class SystemSalesApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SystemSalesApiApplication.class, args);
	}

}
