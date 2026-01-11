package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.web.controller.dto.BookForm;

@Controller
@RequestMapping("/books")
public class BooksController {
    private final CatalogRepositoryPort bookRepo;
    private final PageRequest defaultPageRequest;

    public BooksController(
            CatalogRepositoryPort bookRepo,
            PageRequest defaultPageRequest
    ) {
        this.bookRepo = bookRepo;
        this.defaultPageRequest = defaultPageRequest;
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
        String title = trimToNull(bookForm.getTitle());
        String author = trimToNull(bookForm.getAuthor());
        Integer pubYear = bookForm.getPubYear();
        if (title == null || author == null || pubYear == null) {
            throw new IllegalArgumentException("Title, author, and year are required");
        }
        bookRepo.add(title, author, pubYear);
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
