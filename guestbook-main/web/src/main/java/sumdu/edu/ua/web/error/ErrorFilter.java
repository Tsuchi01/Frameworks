package sumdu.edu.ua.web.error;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class ErrorFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(ErrorFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        StatusCaptureResponse resp = new StatusCaptureResponse((HttpServletResponse) response);

        try {
            chain.doFilter(request, resp);
        } catch (IllegalArgumentException e) {
            log.warn("400 {} {}", req.getMethod(), req.getRequestURI());
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        } catch (IllegalStateException e) {
            log.warn("409 {} {}", req.getMethod(), req.getRequestURI());
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
            return;
        } catch (Exception e) {
            log.error("500 {} {}", req.getMethod(), req.getRequestURI(), e);
            ErrorUtil.sendJsonError(req, resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal server error");
            return;
        }

        int status = resp.getStatus();
        if (status >= 500) {
            log.error("{} {} {}", status, req.getMethod(), req.getRequestURI());
        } else if (status >= 400) {
            log.warn("{} {} {}", status, req.getMethod(), req.getRequestURI());
        }
    }
}
