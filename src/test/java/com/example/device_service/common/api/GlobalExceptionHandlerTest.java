package com.example.device_service.common.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.device_service.device.api.DeviceController;
import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.exception.DeviceDeletionNotAllowedException;
import com.example.device_service.device.exception.DeviceInUseModificationException;
import com.example.device_service.device.exception.DeviceNotFoundException;
import com.example.device_service.device.model.DeviceState;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.lang.reflect.Method;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler handler;
  private HttpServletRequest request;

  @BeforeEach
  void setUp() {
    handler = new GlobalExceptionHandler();
    MockHttpServletRequest mockRequest = new MockHttpServletRequest();
    mockRequest.setRequestURI("/api/devices");
    request = mockRequest;
  }

  @Test
  void handleNotFound_returns404() {
    DeviceNotFoundException ex = new DeviceNotFoundException("Missing device");

    ResponseEntity<ErrorResponse> response = handler.handleNotFound(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(404);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Missing device");
    assertThat(response.getBody().path()).isEqualTo("/api/devices");
  }

  @Test
  void handleForbidden_returnsConflict() {
    DeviceDeletionNotAllowedException ex = new DeviceDeletionNotAllowedException("Cannot delete");

    ResponseEntity<ErrorResponse> response = handler.handleForbidden(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(409);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Cannot delete");
  }

  @Test
  void handleInUseModification_returnsConflict() {
    DeviceInUseModificationException ex =
        new DeviceInUseModificationException("Update forbidden while in-use");

    ResponseEntity<ErrorResponse> response = handler.handleForbidden(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(409);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Update forbidden while in-use");
  }

  @Test
  void handleIllegalArgument_returnsBadRequest() {
    IllegalArgumentException ex = new IllegalArgumentException("Invalid input");

    ResponseEntity<ErrorResponse> response = handler.handleIllegalArgument(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(400);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid input");
  }

  @Test
  void handleValidationException_includesFieldErrors() throws NoSuchMethodException {
    DeviceCreateRequest body = new DeviceCreateRequest("Name", "Brand", DeviceState.AVAILABLE);
    BindingResult bindingResult = new BeanPropertyBindingResult(body, "deviceCreateRequest");
    bindingResult.addError(
        new FieldError("deviceCreateRequest", "name", "Device name is required"));
    bindingResult.addError(
        new FieldError("deviceCreateRequest", "brand", "Device brand is required"));

    Method method = DeviceController.class.getMethod("createDevice", DeviceCreateRequest.class);
    MethodParameter methodParameter = new MethodParameter(method, 0);
    MethodArgumentNotValidException ex =
        new MethodArgumentNotValidException(methodParameter, bindingResult);

    ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(400);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Validation failed");
    assertThat(response.getBody().details())
        .containsExactlyInAnyOrder(
            "name: Device name is required", "brand: Device brand is required");
  }

  @Test
  void handleConstraintViolation_includesViolationDetails() {
    ConstraintViolation<?> violation = mock(ConstraintViolation.class);
    Path path = mock(Path.class);
    when(path.toString()).thenReturn("device.state");
    when(violation.getPropertyPath()).thenReturn(path);
    when(violation.getMessage()).thenReturn("must not be null");

    ConstraintViolationException ex =
        new ConstraintViolationException("Validation failed", Set.of(violation));

    ResponseEntity<ErrorResponse> response = handler.handleConstraintViolation(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(400);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Validation failed");
    assertThat(response.getBody().details()).containsExactly("device.state: must not be null");
  }

  @Test
  void handleGeneric_returnsInternalServerError() {
    Exception ex = new RuntimeException("Unexpected failure");

    ResponseEntity<ErrorResponse> response = handler.handleGeneric(ex, request);

    assertThat(response.getStatusCode().value()).isEqualTo(500);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Unexpected failure");
  }
}
