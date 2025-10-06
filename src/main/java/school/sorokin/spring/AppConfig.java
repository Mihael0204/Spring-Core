package school.sorokin.spring;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan("school.sorokin.spring")
@PropertySource("classpath:application.properties")
public class AppConfig {
}
