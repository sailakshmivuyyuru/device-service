package com.example.device_service.device.api;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.service.DeviceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@Validated
@Tag(name = "Devices", description = "Device management endpoints")
public class DeviceController {

  private final DeviceService deviceService;

  @PostMapping
  public ResponseEntity<DeviceResponse> createDevice(
      @Valid @RequestBody DeviceCreateRequest request) {
    DeviceResponse response = deviceService.create(request);
    return ResponseEntity.created(URI.create("/api/devices/" + response.id())).body(response);
  }
}
