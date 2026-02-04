package com.tcs.ilp.loanverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class LoanverseApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoanverseApplication.class, args);
	}

}
