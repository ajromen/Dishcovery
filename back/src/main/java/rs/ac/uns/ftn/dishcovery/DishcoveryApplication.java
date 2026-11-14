package rs.ac.uns.ftn.dishcovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class DishcoveryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DishcoveryApplication.class, args);
	}

}
