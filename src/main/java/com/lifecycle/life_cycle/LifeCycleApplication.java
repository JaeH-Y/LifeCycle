package com.lifecycle.life_cycle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class LifeCycleApplication {

	public static void main(String[] args) {
		SpringApplication.run(LifeCycleApplication.class, args);
	}

}
