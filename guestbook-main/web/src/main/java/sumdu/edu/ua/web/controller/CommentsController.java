package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.controller.dto.CreateCommentRequest;

import java.time.Instant;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/comments")
public class CommentsController {
    private final CommentService commentService;
    private final CatalogRepositoryPort bookRepo;
    private final CommentRepositoryPort commentRepo;
    private final PageRequest defaultPageRequest;

    public CommentsController(
            CommentService commentService,
            CatalogRepositoryPort bookRepo,
            CommentRepositoryPort commentRepo,
            PageRequest defaultPageRequest
    ) {
        this.commentService = commentService;
        this.bookRepo = bookRepo;
        this.commentRepo = commentRepo;
        this.defaultPageRequest = defaultPageRequest;
    }

    @GetMapping
    public String list(@RequestParam("bookId") long bookId, Model model) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book id");
        }
        Book book = bookRepo.findById(bookId);
        if (book == null) {
            throw new NoSuchElementException("Book not found");
        }

        PageRequest request = new PageRequest(0, defaultPageRequest.getSize(), null);
        Page<Comment> commentsPage = commentRepo.list(bookId, null, null, request);

        CreateCommentRequest form = new CreateCommentRequest();
        form.setBookId(bookId);

        model.addAttribute("book", book);
        model.addAttribute("comments", commentsPage.getItems());
        model.addAttribute("commentForm", form);
        return "book-comments";
    }

    @PostMapping
    public String create(@ModelAttribute("commentForm") CreateCommentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        commentService.createComment(
                request.getBookId(),
                request.getAuthor(),
                request.getText()
        );

        return "redirect:/comments?bookId=" + request.getBookId();
    }

    @PostMapping("/delete")
    public String delete(
            @RequestParam("bookId") long bookId,
            @RequestParam("commentId") long commentId,
            @RequestParam("createdAt") String createdAt
    ) {
        Instant created = Instant.parse(createdAt);
        commentService.delete(bookId, commentId, created);
        return "redirect:/comments?bookId=" + bookId;
    }
}
