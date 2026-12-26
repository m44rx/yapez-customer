package com.pe.yapez_customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// Spring's test context requires a visible constructor for this configuration class.
@SuppressWarnings("PMD.UseUtilityClass")
public class YapezCustomerApplication {

	public static void main(String[] args) {
		SpringApplication.run(YapezCustomerApplication.class, args);
	}

}
