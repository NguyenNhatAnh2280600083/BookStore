package fit.hutech.NguyenNhatAnh;	

import java.util.Collections;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NguyenNhatAnhApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(NguyenNhatAnhApplication.class);
		app.setDefaultProperties(Collections.singletonMap("spring.config.name", "NguyenNhatAnhapplication"));
		app.run(args);
	}

}

