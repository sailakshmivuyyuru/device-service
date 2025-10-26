package com.example.device_service.device.api;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DevicePatchRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.api.dto.DeviceUpdateRequest;
import com.example.device_service.device.model.DeviceState;
import com.example.device_service.device.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@Validated
@Tag(name = "Devices", description = "Device management endpoints")
public class DeviceController {

  private final DeviceService deviceService;

  @Operation(summary = "Create a device", description = "Stores a new device and returns it.")
  @ApiResponse(
      responseCode = "201",
      description = "Device created",
      content = @Content(schema = @Schema(implementation = DeviceResponse.class)))
  @PostMapping
  public ResponseEntity<DeviceResponse> createDevice(
      @Valid @RequestBody DeviceCreateRequest request) {
    DeviceResponse response = deviceService.create(request);
    return ResponseEntity.created(URI.create("/api/devices/" + response.id())).body(response);
  }

  @Operation(summary = "Get a device", description = "Fetches a device by its id.")
  @ApiResponse(
      responseCode = "200",
      description = "Device found",
      content = @Content(schema = @Schema(implementation = DeviceResponse.class)))
  @GetMapping("/{id}")
  public ResponseEntity<DeviceResponse> getDevice(@PathVariable UUID id) {
    return ResponseEntity.ok(deviceService.get(id));
  }

  @Operation(
      summary = "List devices",
      description = "Returns devices with optional brand and state filters.")
  @GetMapping
  public ResponseEntity<List<DeviceResponse>> getDevices(
          @Parameter(description = "Brand to filter by", example = "Random Brand")
          @RequestParam(required = false) String brand,
          @Parameter(description = "State to filter by")
          @RequestParam(required = false) DeviceState state) {
    if (brand != null && state != null) {
      return ResponseEntity.ok(deviceService.getByBrandAndState(brand, state));
    } else if (brand != null) {
      return ResponseEntity.ok(deviceService.getByBrand(brand));
    } else if (state != null) {
      return ResponseEntity.ok(deviceService.getByState(state));
    }
    return ResponseEntity.ok(deviceService.getAll());
  }

  @Operation(summary = "Replace a device", description = "Updates all fields of a device.")
  @PutMapping("/{id}")
  public ResponseEntity<DeviceResponse> updateDevice(
          @PathVariable UUID id, @Valid @RequestBody DeviceUpdateRequest request) {
    return ResponseEntity.ok(deviceService.update(id, request));
  }

  @Operation(summary = "Patch a device", description = "Updates selected fields of a device.")
  @PatchMapping("/{id}")
  public ResponseEntity<DeviceResponse> patchDevice(
          @PathVariable UUID id, @RequestBody DevicePatchRequest request) {
    return ResponseEntity.ok(deviceService.patch(id, request));
  }

  @Operation(summary = "Delete a device", description = "Soft deletes a device by its id.")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
    deviceService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
