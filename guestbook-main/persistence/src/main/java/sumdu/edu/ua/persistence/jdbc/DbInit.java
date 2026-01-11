package sumdu.edu.ua.persistence.jdbc;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import javax.sql.DataSource;
import java.sql.Statement;

public final class DbInit {
    private DbInit() {
    }

    public static void init(DataSource dataSource) {
        try (Connection c = dataSource.getConnection();
             Statement st = c.createStatement()) {

            try (var in = DbInit.class.getClassLoader().getResourceAsStream("schema.sql")) {
                if (in == null) {
                    throw new IllegalStateException("schema.sql not found in resources");
                }
                String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                for (String cmd : sql.split(";")) {
                    if (!cmd.isBlank()) {
                        st.execute(cmd);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("DB schema init failed", e);
        }
    }
}

