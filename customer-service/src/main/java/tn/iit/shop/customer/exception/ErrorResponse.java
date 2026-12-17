package tn.iit.shop.customer.exception;

import java.util.HashMap;
import java.util.Map;

public class ErrorResponse {
  private final int status;
  private final String message;
  private final Map<String, String> errors = new HashMap<>();

  public ErrorResponse(int status, String message) {
    this.status = status;
    this.message = message;
  }

  public int getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }

  public Map<String, String> getErrors() {
    return errors;
  }
}
