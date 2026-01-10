package sumdu.edu.ua.web.error;

import java.time.Instant;

public class ErrorResponse {
    private final int status;
    private final String error;
    private final String path;
    private final Instant timestamp;

    public ErrorResponse(int status, String error, String path, Instant timestamp) {
        this.status = status;
        this.error = error;
        this.path = path;
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getPath() {
        return path;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
