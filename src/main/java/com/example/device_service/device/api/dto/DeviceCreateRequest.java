package com.example.device_service.device.api.dto;

import com.example.device_service.device.model.DeviceState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DeviceCreateRequest(
    @NotBlank(message = "Device name is required") String name,
    @NotBlank(message = "Device brand is required") String brand,
    @NotNull(message = "Device state is required") DeviceState state) {}
