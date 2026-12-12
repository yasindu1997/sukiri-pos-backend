package lk.acpt.sukiri_pos;

import java.util.TimeZone;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInitializer extends SpringBootServletInitializer {

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		TimeZone.setDefault(TimeZone.getTimeZone(SukiriPosApplication.BUSINESS_TIME_ZONE));
		return application.sources(SukiriPosApplication.class);
	}

}
