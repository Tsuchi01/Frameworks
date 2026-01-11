package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.web.controller.dto.BookForm;
import sumdu.edu.ua.web.service.MailService;

@Controller
@RequestMapping("/books")
public class BooksController {
    private static final Logger log = LoggerFactory.getLogger(BooksController.class);
    private final CatalogRepositoryPort bookRepo;
    private final PageRequest defaultPageRequest;
    private final MailService mailService;

    public BooksController(
            CatalogRepositoryPort bookRepo,
            PageRequest defaultPageRequest,
            MailService mailService
    ) {
        this.bookRepo = bookRepo;
        this.defaultPageRequest = defaultPageRequest;
        this.mailService = mailService;
    }

    @GetMapping
    public String list(Model model) {
        PageRequest request = new PageRequest(
                defaultPageRequest.getPage(),
                defaultPageRequest.getSize(),
                null
        );
        Page<Book> books = bookRepo.search(null, request);
        model.addAttribute("books", books.getItems());
        return "books";
    }

    @GetMapping({"/new", "/add"})
    public String showAddForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        return "book-add";
    }

    @PostMapping
    public String create(@ModelAttribute("bookForm") BookForm bookForm) {
        log.info("Received new book request: title='{}', author='{}', year={}",
                bookForm.getTitle(), bookForm.getAuthor(), bookForm.getPubYear());
        String title = trimToNull(bookForm.getTitle());
        String author = trimToNull(bookForm.getAuthor());
        Integer pubYear = bookForm.getPubYear();
        if (title == null || author == null || pubYear == null) {
            throw new IllegalArgumentException("Title, author, and year are required");
        }
        Book book = bookRepo.add(title, author, pubYear);
        log.info("Book persisted: id={}, title='{}'", book.getId(), book.getTitle());
        boolean mailSent = mailService.sendNewBookEmail(book);
        if (!mailSent) {
            log.warn("Email not sent for book id={}", book.getId());
        }
        return "redirect:/books";
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
