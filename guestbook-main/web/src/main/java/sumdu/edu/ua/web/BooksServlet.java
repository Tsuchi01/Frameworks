package sumdu.edu.ua.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sumdu.edu.ua.config.Beans;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.web.error.ErrorUtil;

import java.io.IOException;

public class BooksServlet extends HttpServlet {
    private CatalogRepositoryPort bookRepo;
    private CommentRepositoryPort commentRepo;

    @Override
    public void init() {
        this.bookRepo = Beans.getBookRepo();
        this.commentRepo = Beans.getCommentRepo();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            showCatalog(req, resp);
        } else {
            showBook(req, resp, pathInfo);
        }
    }

    private void showCatalog(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = trimToNull(req.getParameter("q"));
        String sort = trimToNull(req.getParameter("sort"));
        int page = parseInt(req.getParameter("page"), 0);
        int size = parseInt(req.getParameter("size"), 10);

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination");
        }

        PageRequest request = new PageRequest(page, size, sort);
        Page<Book> booksPage = bookRepo.search(q, request);

        long totalPages = Math.max(1, (booksPage.getTotal() + size - 1) / size);

        req.setAttribute("books", booksPage.getItems());
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", booksPage.getTotal());
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("query", q);
        req.setAttribute("sort", sort);

        req.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(req, resp);
    }

    private void showBook(HttpServletRequest req, HttpServletResponse resp, String pathInfo)
            throws ServletException, IOException {
        String raw = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (raw.isBlank() || raw.contains("/")) {
            throw new IllegalArgumentException("Invalid book id");
        }

        long bookId;
        try {
            bookId = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid book id");
        }

        var book = bookRepo.findById(bookId);
        if (book == null) {
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Book not found");
            return;
        }

        int page = parseInt(req.getParameter("cpage"), 0);
        int size = parseInt(req.getParameter("csize"), 10);
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination");
        }

        PageRequest request = new PageRequest(page, size, null);
        var commentsPage = commentRepo.list(bookId, null, null, request);
        long totalPages = Math.max(1, (commentsPage.getTotal() + size - 1) / size);

        req.setAttribute("book", book);
        req.setAttribute("comments", commentsPage.getItems());
        req.setAttribute("cpage", page);
        req.setAttribute("csize", size);
        req.setAttribute("commentTotalPages", totalPages);

        req.getRequestDispatcher("/WEB-INF/views/book-comments.jsp").forward(req, resp);
    }

    private int parseInt(String value, int def) {
        if (value == null) {
            return def;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return def;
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
