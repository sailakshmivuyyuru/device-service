package com.example.device_service.device.service;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DevicePatchRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.api.dto.DeviceUpdateRequest;
import com.example.device_service.device.model.Device;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

  public Device toEntity(DeviceCreateRequest request) {
    return new Device(request.name().trim(), request.brand().trim(), request.state());
  }

  public void applyFullUpdate(Device device, DeviceUpdateRequest request) {
    device.setName(request.name().trim());
    device.setBrand(request.brand().trim());
    device.setState(request.state());
  }

  public void applyPartialUpdate(Device device, DevicePatchRequest request) {
    if (request.name() != null) {
      device.setName(request.name().trim());
    }
    if (request.brand() != null) {
      device.setBrand(request.brand().trim());
    }
    if (request.state() != null) {
      device.setState(request.state());
    }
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
