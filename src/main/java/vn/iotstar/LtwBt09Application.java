package vn.iotstar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LtwBt09Application {

	public static void main(String[] args) {
		SpringApplication.run(LtwBt09Application.class, args);
	}
}
