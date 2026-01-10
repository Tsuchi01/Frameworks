package sumdu.edu.ua.config;

import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;

import java.lang.reflect.Method;

public final class Beans {
    private static CatalogRepositoryPort bookRepo;
    private static CommentRepositoryPort commentRepo;
    private static CommentService commentService;

    private Beans() {
    }

    public static void init() {
        invokeDbInit();
        bookRepo = newInstance(
                "sumdu.edu.ua.persistence.jdbc.JdbcBookRepository",
                CatalogRepositoryPort.class
        );
        commentRepo = newInstance(
                "sumdu.edu.ua.persistence.jdbc.JdbcCommentRepository",
                CommentRepositoryPort.class
        );
        commentService = new CommentService(commentRepo);
    }

    public static CatalogRepositoryPort getBookRepo() {
        return bookRepo;
    }

    public static CommentRepositoryPort getCommentRepo() {
        return commentRepo;
    }

    public static CommentService getCommentService() {
        return commentService;
    }

    private static void invokeDbInit() {
        try {
            Class<?> clazz = Class.forName("sumdu.edu.ua.persistence.jdbc.DbInit");
            Method init = clazz.getMethod("init");
            init.invoke(null);
        } catch (Exception e) {
            throw new IllegalStateException("DB init failed", e);
        }
    }

    private static <T> T newInstance(String className, Class<T> type) {
        try {
            Class<?> clazz = Class.forName(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            return type.cast(instance);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot create " + className, e);
        }
    }
}
