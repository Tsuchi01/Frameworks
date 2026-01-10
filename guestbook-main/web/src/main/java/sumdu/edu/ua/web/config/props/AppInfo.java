package sumdu.edu.ua.web.config.props;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppInfo {

    @Value("${app.title}")
    private String title;

    public String getTitle() {
        return title;
    }
}
