package minha.contaCerta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync 
@SpringBootApplication
public class ContaCertaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContaCertaApplication.class, args);
	}

}
