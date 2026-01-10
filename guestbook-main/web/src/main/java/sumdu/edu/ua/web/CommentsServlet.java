package sumdu.edu.ua.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.error.ErrorUtil;

import java.io.IOException;
import java.time.Instant;

public class CommentsServlet extends HttpServlet {
    private final CatalogRepositoryPort bookRepo;
    private final CommentService commentService;

    public CommentsServlet(CatalogRepositoryPort bookRepo, CommentService commentService) {
        this.bookRepo = bookRepo;
        this.commentService = commentService;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String method = req.getParameter("_method");

        if ("delete".equalsIgnoreCase(method)) {
            deleteComment(req, resp);
            return;
        }

        addComment(req, resp);
    }

    private void addComment(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long bookId = parseLong(req.getParameter("bookId"));
        if (bookRepo.findById(bookId) == null) {
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Book not found");
            return;
        }

        String author = req.getParameter("author");
        String text = req.getParameter("text");

        commentService.add(bookId, author, text);
        resp.sendRedirect(req.getContextPath() + "/books/" + bookId);
    }

    private void deleteComment(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long bookId = parseLong(req.getParameter("bookId"));
        long commentId = parseLong(req.getParameter("commentId"));
        String createdAtStr = req.getParameter("createdAt");
        Instant createdAt = null;
        if (createdAtStr != null) {
            try {
                createdAt = Instant.parse(createdAtStr);
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid createdAt");
            }
        }

        if (bookRepo.findById(bookId) == null) {
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Book not found");
            return;
        }

        commentService.delete(bookId, commentId, createdAt);
        resp.sendRedirect(req.getContextPath() + "/books/" + bookId);
    }

    private long parseLong(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing id");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid id");
        }
    }
}
