package sumdu.edu.ua.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.infrastructure.ApplicationInitializer;
import sumdu.edu.ua.web.javalin.BooksRoutes;
import sumdu.edu.ua.web.javalin.CommentsRoutes;

import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public class JavalinBookApp {
    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    public static void main(String[] args) {
        CatalogRepositoryPort bookRepo = ApplicationInitializer.createCatalogRepository();
        CommentRepositoryPort commentRepo = ApplicationInitializer.createCommentRepository();

        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Javalin app = Javalin.create(cfg -> {
            cfg.jsonMapper(new JavalinJackson(mapper));
            cfg.staticFiles.add(staticFiles -> {
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
        });

        app.before(ctx -> {
            ctx.attribute("startTime", System.nanoTime());
            String query = ctx.queryString();
            String suffix = query == null ? "" : "?" + query;
            log.info("-> {} {}{}", ctx.method(), ctx.path(), suffix);
        });

        app.after(ctx -> {
            Long start = ctx.attribute("startTime");
            long elapsedMs = start == null ? -1 : (System.nanoTime() - start) / 1_000_000;
            log.info("<- {} {} {}ms", ctx.status(), ctx.path(), elapsedMs);
        });

        app.exception(IllegalArgumentException.class, (e, ctx) -> ctx.status(400).json(
                Map.of("error", "bad_request", "message", e.getMessage() == null ? "" : e.getMessage())
        ));
        app.exception(Exception.class, (e, ctx) -> ctx.status(500).json(
                Map.of("error", "internal_error", "message", "Unexpected error")
        ));

        new BooksRoutes(bookRepo).register(app);
        new CommentsRoutes(commentRepo, bookRepo).register(app);

        app.get("/books", ctx -> ctx.redirect("/books.html"));
        app.get("/comments", ctx -> ctx.redirect("/book-comments.html"));

        int port = resolvePort();
        app.start(port);
        log.info("Started at http://localhost:{}/books", port);
    }

    private static int resolvePort() {
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                return Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
                return 8080;
            }
        }

        Properties props = new Properties();
        try (InputStream in = JavalinBookApp.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
                String port = props.getProperty("server.port");
                if (port != null && !port.isBlank()) {
                    return Integer.parseInt(port.trim());
                }
            }
        } catch (Exception ignored) {
            return 8080;
        }
        return 8080;
    }
}
