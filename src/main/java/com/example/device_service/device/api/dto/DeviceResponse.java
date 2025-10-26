package com.example.device_service.device.api.dto;

import com.example.device_service.device.model.DeviceState;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DeviceResponse(
    UUID id, String name, String brand, DeviceState state, OffsetDateTime creationTime) {}
