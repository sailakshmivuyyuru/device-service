package com.example.device_service.device.api.dto;

import com.example.device_service.device.model.DeviceState;

public record DevicePatchRequest(String name, String brand, DeviceState state) {}
