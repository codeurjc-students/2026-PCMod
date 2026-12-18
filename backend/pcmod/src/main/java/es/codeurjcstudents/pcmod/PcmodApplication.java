package es.codeurjcstudents.pcmod;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for the PCMod Spring Boot application.
 */
@EnableAsync
@SpringBootApplication
public class PcmodApplication {

	public static void main(String[] args) {
		SpringApplication.run(PcmodApplication.class, args);
	}

}
