package br.senac.pi.oficio.ui.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {

    List<Map<String, String>> errors = ex.getBindingResult()
      .getFieldErrors()
      .stream()
      .map(this::toError)
      .toList();

    Map<String, Object> body = new HashMap<>();
    body.put("message", "Dados inválidos. Verifique os campos.");
    body.put("errors", errors);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  private Map<String, String> toError(FieldError e) {
    Map<String, String> m = new HashMap<>();
    m.put("field", e.getField());
    m.put("message", e.getDefaultMessage());
    return m;
  }
}
