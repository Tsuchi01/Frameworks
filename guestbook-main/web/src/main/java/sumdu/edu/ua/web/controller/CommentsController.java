package sumdu.edu.ua.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.controller.dto.CreateCommentRequest;

@RestController
@RequestMapping("/comments")
public class CommentsController {
    private final CommentService commentService;

    public CommentsController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> create(@RequestBody CreateCommentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        Comment created = commentService.createComment(
                request.getBookId(),
                request.getAuthor(),
                request.getText()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}