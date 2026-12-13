package com.juniverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

/**
 * The Class SpringWebfluxAcademyFunctionalApplication.
 *
 * @author ajuarez
 */
@SpringBootApplication
@EnableR2dbcAuditing
public class SpringWebfluxAcademyFunctionalApplication {

	/**
	 * Starts the Spring Boot application.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(SpringWebfluxAcademyFunctionalApplication.class, args);
	}

}
