package sumdu.edu.ua.web.javalin;

import io.javalin.Javalin;
import io.javalin.http.Context;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.web.javalin.dto.CreateCommentRequest;

import java.util.Map;

public class CommentsRoutes {
    private final CommentRepositoryPort commentRepo;
    private final CatalogRepositoryPort bookRepo;

    public CommentsRoutes(CommentRepositoryPort commentRepo, CatalogRepositoryPort bookRepo) {
        this.commentRepo = commentRepo;
        this.bookRepo = bookRepo;
    }

    public void register(Javalin app) {
        app.get("/api/comments", this::list);
        app.post("/api/comments", this::create);
        app.delete("/api/comments/{commentId}", this::delete);
    }

    private void list(Context ctx) {
        long bookId = parseLong(ctx.queryParam("bookId"), "bookId is required");
        Book book = bookRepo.findById(bookId);
        if (book == null) {
            ctx.status(404).json(Map.of("error", "not_found", "message", "Book not found"));
            return;
        }

        var comments = commentRepo.list(bookId, null, null, new PageRequest(0, 20, null));
        ctx.json(Map.of("book", book, "comments", comments.getItems()));
    }

    private void create(Context ctx) {
        CreateCommentRequest request = readCommentRequest(ctx);
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        long bookId = request.getBookId();
        String author = trimToNull(request.getAuthor());
        String text = trimToNull(request.getText());

        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid bookId");
        }
        if (author == null || text == null) {
            throw new IllegalArgumentException("Author and text are required");
        }

        if (bookRepo.findById(bookId) == null) {
            ctx.status(404).json(Map.of("error", "not_found", "message", "Book not found"));
            return;
        }

        commentRepo.add(bookId, author, text);
        ctx.status(201).json(Map.of("status", "ok"));
    }

    private void delete(Context ctx) {
        long bookId = parseLong(ctx.queryParam("bookId"), "bookId is required");
        long commentId = parseLong(ctx.pathParam("commentId"), "commentId is required");

        if (bookId <= 0 || commentId <= 0) {
            throw new IllegalArgumentException("Invalid IDs");
        }

        commentRepo.delete(bookId, commentId);
        ctx.status(200).json(Map.of("status", "deleted"));
    }

    private CreateCommentRequest readCommentRequest(Context ctx) {
        String contentType = ctx.contentType();
        if (contentType != null && contentType.contains("application/json")) {
            return ctx.bodyAsClass(CreateCommentRequest.class);
        }

        String bookId = ctx.formParam("bookId");
        String author = ctx.formParam("author");
        String text = ctx.formParam("text");
        if (bookId == null && author == null && text == null) {
            return null;
        }

        CreateCommentRequest request = new CreateCommentRequest();
        request.setBookId(parseLong(bookId, "bookId is required"));
        request.setAuthor(author);
        request.setText(text);
        return request;
    }

    private long parseLong(String raw, String message) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid number");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
