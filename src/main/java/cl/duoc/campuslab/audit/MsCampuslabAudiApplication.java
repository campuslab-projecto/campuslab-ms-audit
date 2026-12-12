package cl.duoc.campuslab.audit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MsCampuslabAudiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsCampuslabAudiApplication.class, args);
	}

}
