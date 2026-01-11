package sumdu.edu.ua.web.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.web.controller.dto.BookDetailsDto;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/books")
public class BooksController {
    private final CatalogRepositoryPort bookRepo;
    private final CommentRepositoryPort commentRepo;
    private final PageRequest defaultPageRequest;

    public BooksController(
            CatalogRepositoryPort bookRepo,
            CommentRepositoryPort commentRepo,
            PageRequest defaultPageRequest
    ) {
        this.bookRepo = bookRepo;
        this.commentRepo = commentRepo;
        this.defaultPageRequest = defaultPageRequest;
    }

    @GetMapping
    public Page<Book> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        int resolvedPage = page == null ? defaultPageRequest.getPage() : page;
        int resolvedSize = size == null ? defaultPageRequest.getSize() : size;

        if (resolvedPage < 0 || resolvedSize < 1 || resolvedSize > 100) {
            throw new IllegalArgumentException("Invalid pagination");
        }

        PageRequest request = new PageRequest(resolvedPage, resolvedSize, trimToNull(sort));
        return bookRepo.search(trimToNull(q), request);
    }

    @GetMapping("/{id}")
    public BookDetailsDto getById(
            @PathVariable("id") long id,
            @RequestParam(required = false) Integer cpage,
            @RequestParam(required = false) Integer csize
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid book id");
        }

        Book book = bookRepo.findById(id);
        if (book == null) {
            throw new NoSuchElementException("Book not found");
        }

        int resolvedPage = cpage == null ? 0 : cpage;
        int resolvedSize = csize == null ? defaultPageRequest.getSize() : csize;

        if (resolvedPage < 0 || resolvedSize < 1 || resolvedSize > 100) {
            throw new IllegalArgumentException("Invalid pagination");
        }

        PageRequest request = new PageRequest(resolvedPage, resolvedSize, null);
        var commentsPage = commentRepo.list(id, null, null, request);
        return new BookDetailsDto(book, commentsPage.getItems());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}