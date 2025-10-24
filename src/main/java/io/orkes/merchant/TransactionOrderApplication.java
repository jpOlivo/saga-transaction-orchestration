package io.orkes.merchant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"io.orkes"})
public class TransactionOrderApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransactionOrderApplication.class, args);
	}

}
