package sumdu.edu.ua.persistence.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcBookRepository implements CatalogRepositoryPort {
    private static final Logger log = LoggerFactory.getLogger(JdbcBookRepository.class);

    private final DataSource dataSource;

    public JdbcBookRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Page<Book> search(String q, PageRequest request) {
        List<Book> items = new ArrayList<>();
        long total = 0;

        String orderBy = resolveOrderBy(request.getSort());
        String baseSql = "from books where 1=1";
        String qNormalized = q == null ? "" : q.toLowerCase();
        boolean hasQuery = !qNormalized.isBlank();
        if (hasQuery) {
            baseSql += " and (lower(title) like ? or lower(author) like ?)";
        }

        String sql = "select id, title, author, pub_year " + baseSql
                + " order by " + orderBy + " limit ? offset ?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            int i = 1;
            if (hasQuery) {
                String pattern = "%" + qNormalized + "%";
                ps.setString(i++, pattern);
                ps.setString(i++, pattern);
            }
            ps.setInt(i++, request.getSize());
            ps.setInt(i, request.getOffset());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new Book(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("pub_year")
                    ));
                }
            }

            String countSql = "select count(*) " + baseSql;
            try (PreparedStatement countPs = c.prepareStatement(countSql)) {
                if (hasQuery) {
                    String pattern = "%" + qNormalized + "%";
                    countPs.setString(1, pattern);
                    countPs.setString(2, pattern);
                }
                try (ResultSet rs = countPs.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("DB query error", e);
            throw new RuntimeException("DB query error", e);
        }

        return new Page<>(items, request, total);
    }

    @Override
    public Book findById(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "select id, title, author, pub_year from books where id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("pub_year")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            log.error("DB query error", e);
            throw new RuntimeException("DB query error", e);
        }
    }

    @Override
    public Book add(String title, String author, int pubYear) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "insert into books(title, author, pub_year) values (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, pubYear);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    return new Book(id, title, author, pubYear);
                }
            }
            throw new RuntimeException("Insert succeeded but no ID generated");
        } catch (SQLException e) {
            log.error("DB insert book failed", e);
            throw new RuntimeException("DB insert book failed", e);
        }
    }

    private String resolveOrderBy(String sort) {
        if (sort == null || sort.isBlank()) {
            return "id desc";
        }
        return switch (sort) {
            case "id_asc" -> "id asc";
            case "title" -> "title asc";
            case "author" -> "author asc";
            case "year_asc" -> "pub_year asc";
            case "year_desc" -> "pub_year desc";
            default -> "id desc";
        };
    }
}
