package sumdu.edu.ua.infrastructure;

import org.h2.jdbcx.JdbcDataSource;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.persistence.jdbc.DbInit;
import sumdu.edu.ua.persistence.jdbc.JdbcBookRepository;
import sumdu.edu.ua.persistence.jdbc.JdbcCommentRepository;

import javax.sql.DataSource;
import java.io.InputStream;
import java.util.Properties;

public final class ApplicationInitializer {
    private static final String DEFAULT_URL = "jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE";
    private static final String DEFAULT_USER = "sa";
    private static final String DEFAULT_PASS = "";

    private static final DataSource dataSource = buildDataSource();

    static {
        DbInit.init(dataSource);
    }

    private ApplicationInitializer() {
    }

    public static CatalogRepositoryPort createCatalogRepository() {
        return new JdbcBookRepository(dataSource);
    }

    public static CommentRepositoryPort createCommentRepository() {
        return new JdbcCommentRepository(dataSource);
    }

    private static DataSource buildDataSource() {
        Properties props = loadProperties();
        String url = props.getProperty("app.db.url", DEFAULT_URL);
        String user = props.getProperty("app.db.user", DEFAULT_USER);
        String pass = props.getProperty("app.db.pass", DEFAULT_PASS);

        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL(url);
        ds.setUser(user);
        ds.setPassword(pass);
        return ds;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = ApplicationInitializer.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
            return props;
        }
        return props;
    }
}
