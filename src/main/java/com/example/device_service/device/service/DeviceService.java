package com.example.device_service.device.service;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;

public interface DeviceService {

  DeviceResponse create(DeviceCreateRequest request);
}
