package com.example.device_service.device.service;

import java.util.List;
import java.util.UUID;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.model.DeviceState;

public interface DeviceService {

  DeviceResponse create(DeviceCreateRequest request);

  DeviceResponse get(UUID id);

  List<DeviceResponse> getAll();

  List<DeviceResponse> getByBrand(String brand);

  List<DeviceResponse> getByState(DeviceState state);

  List<DeviceResponse> getByBrandAndState(String brand, DeviceState state);

}
