package org.revature.revplaydupe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class RevPlayDupeApplication {

	public static void main(String[] args) {
		SpringApplication.run(RevPlayDupeApplication.class, args);
	}

}
