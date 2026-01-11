package sumdu.edu.ua.persistence.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JdbcCommentRepository implements CommentRepositoryPort {
    private static final Logger log = LoggerFactory.getLogger(JdbcCommentRepository.class);

    private final DataSource dataSource;

    public JdbcCommentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Comment add(long bookId, String author, String text) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "insert into comments(book_id, author, text) values (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, bookId);
            ps.setString(2, author);
            ps.setString(3, text);
            ps.executeUpdate();

            long id;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RuntimeException("Insert succeeded but no ID generated");
                }
                id = keys.getLong(1);
            }

            Instant createdAt = fetchCreatedAt(c, id);
            log.info("DB: new comment #{}, book={}, author='{}', len={}",
                    id, bookId, author, text.length());
            return new Comment(id, bookId, author, text, createdAt);
        } catch (SQLException e) {
            log.error("DB insert error", e);
            throw new RuntimeException("DB insert error", e);
        }
    }

    @Override
    public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
        List<Comment> items = new ArrayList<>();
        long total = 0;

        StringBuilder sql = new StringBuilder(
                "select id, author, text, created_at from comments where book_id = ?"
        );
        boolean hasAuthor = author != null && !author.isBlank();
        if (hasAuthor) {
            sql.append(" and author like ?");
        }
        if (since != null) {
            sql.append(" and created_at >= ?");
        }
        sql.append(" order by created_at desc limit ? offset ?");

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            int i = 1;
            ps.setLong(i++, bookId);

            if (hasAuthor) {
                ps.setString(i++, "%" + author + "%");
            }
            if (since != null) {
                ps.setTimestamp(i++, Timestamp.from(since));
            }

            ps.setInt(i++, request.getSize());
            ps.setInt(i, request.getOffset());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new Comment(
                            rs.getLong("id"),
                            bookId,
                            rs.getString("author"),
                            rs.getString("text"),
                            rs.getTimestamp("created_at").toInstant()
                    ));
                }
            }

            StringBuilder countSql = new StringBuilder(
                    "select count(*) from comments where book_id = ?"
            );
            if (hasAuthor) {
                countSql.append(" and author like ?");
            }
            if (since != null) {
                countSql.append(" and created_at >= ?");
            }

            try (PreparedStatement countPs = c.prepareStatement(countSql.toString())) {
                int j = 1;
                countPs.setLong(j++, bookId);
                if (hasAuthor) {
                    countPs.setString(j++, "%" + author + "%");
                }
                if (since != null) {
                    countPs.setTimestamp(j++, Timestamp.from(since));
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
    public void delete(long bookId, long commentId) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "delete from comments where id = ? and book_id = ?")) {
            ps.setLong(1, commentId);
            ps.setLong(2, bookId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                log.info("DB: deleted comment #{} for book {}", commentId, bookId);
            }
        } catch (SQLException e) {
            log.error("DB delete error", e);
            throw new RuntimeException("DB delete error", e);
        }
    }

    private Instant fetchCreatedAt(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "select created_at from comments where id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp("created_at").toInstant();
                }
            }
        }
        throw new RuntimeException("Inserted comment not found for id=" + id);
    }
}