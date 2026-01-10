package sumdu.edu.ua.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Duration;
import java.time.Instant;

@Service
public class CommentService {
    private static final Logger log = LoggerFactory.getLogger(CommentService.class);
    private static final long DELETE_LIMIT_HOURS = 24;

    private final CommentRepositoryPort repo;

    public CommentService(CommentRepositoryPort repo) {
        this.repo = repo;
    }

    public void add(long bookId, String author, String text) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid bookId");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author is required");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text is required");
        }
        if (author.length() > 64 || text.length() > 1000) {
            throw new IllegalArgumentException("Author or text too long");
        }

        repo.add(bookId, author.trim(), text.trim());
        log.info("Comment created: bookId={}, author='{}', textLength={}",
                bookId, author.trim(), text.trim().length());
    }

    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            throw new IllegalArgumentException("Invalid IDs");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        long hours = Duration.between(createdAt, Instant.now()).toHours();
        if (hours > DELETE_LIMIT_HOURS) {
            throw new IllegalStateException("Comment too old to delete");
        }
        repo.delete(bookId, commentId);
        log.info("Comment deleted: bookId={}, commentId={}", bookId, commentId);
    }
}

