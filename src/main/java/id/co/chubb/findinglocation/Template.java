package id.co.chubb.findinglocation;

import id.co.chubb.findinglocation.config.ApplicationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({ApplicationProperties.class})
public class Template {

	public static void main(String[] args) {
		SpringApplication.run(Template.class, args);
	}

}
