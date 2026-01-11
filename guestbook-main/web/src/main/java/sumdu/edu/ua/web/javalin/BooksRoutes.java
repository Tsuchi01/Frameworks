package sumdu.edu.ua.web.javalin;

import io.javalin.Javalin;
import io.javalin.http.Context;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.web.javalin.dto.CreateBookRequest;

public class BooksRoutes {
    private final CatalogRepositoryPort bookRepo;

    public BooksRoutes(CatalogRepositoryPort bookRepo) {
        this.bookRepo = bookRepo;
    }

    public void register(Javalin app) {
        app.get("/api/books", this::list);
        app.post("/api/books", this::create);
    }

    private void list(Context ctx) {
        String q = trimToNull(ctx.queryParam("q"));
        int page = parseInt(ctx.queryParam("page"), 0);
        int size = parseInt(ctx.queryParam("size"), 10);

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination");
        }

        PageRequest request = new PageRequest(page, size, null);
        Page<Book> result = bookRepo.search(q, request);
        ctx.json(result);
    }

    private void create(Context ctx) {
        CreateBookRequest request = ctx.bodyAsClass(CreateBookRequest.class);
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        String title = trimToNull(request.getTitle());
        String author = trimToNull(request.getAuthor());
        int year = request.getPubYear();

        if (title == null || author == null) {
            throw new IllegalArgumentException("Title and author are required");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("Publication year must be positive");
        }

        Book created = bookRepo.add(title, author, year);
        ctx.status(201).json(created);
    }

    private int parseInt(String raw, int defaultValue) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.trim());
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
