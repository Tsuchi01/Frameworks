package sumdu.edu.ua.web.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.BooksServlet;
import sumdu.edu.ua.web.CommentsServlet;
import sumdu.edu.ua.web.config.props.AppInfo;
import sumdu.edu.ua.web.error.ErrorFilter;

@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<BooksServlet> booksServlet(
            CatalogRepositoryPort bookRepo,
            CommentRepositoryPort commentRepo,
            AppInfo appInfo,
            PageRequest defaultPageRequest
    ) {
        BooksServlet servlet = new BooksServlet(bookRepo, commentRepo, appInfo, defaultPageRequest);
        return new ServletRegistrationBean<>(servlet, "/books", "/books/*");
    }

    @Bean
    public ServletRegistrationBean<CommentsServlet> commentsServlet(
            CatalogRepositoryPort bookRepo,
            CommentService commentService
    ) {
        CommentsServlet servlet = new CommentsServlet(bookRepo, commentService);
        return new ServletRegistrationBean<>(servlet, "/comments", "/comments/*");
    }

    @Bean
    public FilterRegistrationBean<ErrorFilter> errorFilter() {
        FilterRegistrationBean<ErrorFilter> frb = new FilterRegistrationBean<>();
        frb.setFilter(new ErrorFilter());
        frb.addUrlPatterns("/*");
        frb.setOrder(1);
        return frb;
    }

    @Bean
    public PageRequest defaultPageRequest() {
        return new PageRequest(0, 20, null);
    }
}

