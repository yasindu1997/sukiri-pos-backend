package lk.acpt.sukiri_pos;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SukiriPosApplication {

	/** Business time zone: all business days, reports and timestamps use Sri Lanka time. */
	public static final String BUSINESS_TIME_ZONE = "Asia/Colombo";

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(BUSINESS_TIME_ZONE));
		SpringApplication.run(SukiriPosApplication.class, args);
	}

}
