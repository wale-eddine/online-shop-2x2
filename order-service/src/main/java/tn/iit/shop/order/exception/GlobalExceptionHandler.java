package tn.iit.shop.order.exception;

import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex) {
    return error(404, ex.getMessage());
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> conflict(ConflictException ex) {
    return error(409, ex.getMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> databaseConflict(DataIntegrityViolationException ex) {
    return error(409, "Data conflicts with an existing resource");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
    ErrorResponse body = new ErrorResponse(400, "Validation failed");
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(e -> body.getErrors().put(e.getField(), e.getDefaultMessage()));
    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> malformed(HttpMessageNotReadableException ex) {
    return error(400, "Malformed JSON request");
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> invalidType(MethodArgumentTypeMismatchException ex) {
    return error(400, "Invalid value for " + ex.getName());
  }

  @ExceptionHandler(FeignException.class)
  public ResponseEntity<ErrorResponse> unavailable(FeignException ex) {
    return error(503, "A required service is not available");
  }

  private ResponseEntity<ErrorResponse> error(int status, String message) {
    return ResponseEntity.status(status).body(new ErrorResponse(status, message));
  }
}
