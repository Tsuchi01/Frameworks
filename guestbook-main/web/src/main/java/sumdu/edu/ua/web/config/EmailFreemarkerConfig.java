package sumdu.edu.ua.web.config;

import freemarker.template.TemplateExceptionHandler;
import freemarker.template.DefaultObjectWrapperBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
public class EmailFreemarkerConfig {
    @Bean(name = "emailFreemarkerConfiguration")
    public freemarker.template.Configuration emailFreemarkerConfiguration() {
        freemarker.template.Configuration cfg =
                new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_32);
        cfg.setClassLoaderForTemplateLoading(
                EmailFreemarkerConfig.class.getClassLoader(),
                "/mail-templates/"
        );
        cfg.setDefaultEncoding(StandardCharsets.UTF_8.name());
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setObjectWrapper(
                new DefaultObjectWrapperBuilder(
                        freemarker.template.Configuration.VERSION_2_3_32
                ).build()
        );
        return cfg;
    }
}
