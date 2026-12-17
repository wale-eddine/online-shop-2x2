package tn.iit.shop.gateway.exception;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(RestClientException.class)
  public ResponseEntity<Map<String, Object>> unavailable(RestClientException ex) {
    return error(503, "The requested service is not available");
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<Map<String, Object>> notFound(NoResourceFoundException ex) {
    return error(404, "Route not found");
  }

  private ResponseEntity<Map<String, Object>> error(int status, String message) {
    return ResponseEntity.status(status)
        .body(
            Map.of(
                "status", status,
                "message", message,
                "errors", Map.of()));
  }
}
