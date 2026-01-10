package sumdu.edu.ua.web.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;

public final class ErrorUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    private ErrorUtil() {
    }

    public static void sendJsonError(
            HttpServletRequest req,
            HttpServletResponse resp,
            int status,
            String message
    ) throws IOException {
        resp.resetBuffer();
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        ErrorResponse body = new ErrorResponse(
                status,
                message,
                req.getRequestURI(),
                Instant.now()
        );
        mapper.writeValue(resp.getOutputStream(), body);
    }
}
