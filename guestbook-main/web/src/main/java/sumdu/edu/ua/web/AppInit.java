package sumdu.edu.ua.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication(scanBasePackages = "sumdu.edu.ua")
public class AppInit {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AppInit.class, args);
        String port = context.getEnvironment().getProperty("local.server.port");
        if (port == null) {
            port = context.getEnvironment().getProperty("server.port", "8080");
        }
        System.out.println("Started at http://localhost:" + port + "/books");
    }
}
