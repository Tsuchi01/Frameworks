package sumdu.edu.ua.persistence.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.persistence.jdbc.DbInit;

import javax.sql.DataSource;

@Configuration
public class DbInitRunner {

    @Bean
    public ApplicationRunner initDb(DataSource dataSource) {
        return args -> DbInit.init(dataSource);
    }
}
