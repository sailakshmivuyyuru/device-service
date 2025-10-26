package com.example.device_service.device.service;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.model.Device;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

  public Device toEntity(DeviceCreateRequest request) {
    return new Device(request.name().trim(), request.brand().trim(), request.state());
  }

  public DeviceResponse toResponse(Device device) {
    return new DeviceResponse(
        device.getId(),
        device.getName(),
        device.getBrand(),
        device.getState(),
        device.getCreationTime());
  }
}
