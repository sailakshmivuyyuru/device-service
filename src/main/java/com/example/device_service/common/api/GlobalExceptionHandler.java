package com.example.device_service.common.api;

import com.example.device_service.device.exception.DeviceDeletionNotAllowedException;
import com.example.device_service.device.exception.DeviceInUseModificationException;
import com.example.device_service.device.exception.DeviceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DeviceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(
      DeviceNotFoundException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), Collections.emptyList(), request);
  }

  @ExceptionHandler({
    DeviceInUseModificationException.class,
    DeviceDeletionNotAllowedException.class
  })
  public ResponseEntity<ErrorResponse> handleForbidden(
      RuntimeException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), Collections.emptyList(), request);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(
      IllegalArgumentException ex, HttpServletRequest request) {
    return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), Collections.emptyList(), request);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    List<String> details =
        ex.getBindingResult().getAllErrors().stream()
            .map(
                error -> {
                  if (error instanceof FieldError fieldError) {
                    return "%s: %s"
                        .formatted(fieldError.getField(), fieldError.getDefaultMessage());
                  }
                  return error.getDefaultMessage();
                })
            .collect(Collectors.toList());
    return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", details, request);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(
      ConstraintViolationException ex, HttpServletRequest request) {
    List<String> details =
        ex.getConstraintViolations().stream()
            .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
            .toList();
    return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", details, request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
    return buildResponse(
        HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), Collections.emptyList(), request);
  }

  private ResponseEntity<ErrorResponse> buildResponse(
      HttpStatus status, String message, List<String> details, HttpServletRequest request) {
    ErrorResponse body =
        new ErrorResponse(
            OffsetDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            details,
            request.getRequestURI());
    return ResponseEntity.status(status).body(body);
  }
}
