package com.example.device_service.device.model;

import lombok.Getter;

@Getter
public enum DeviceState {
    AVAILABLE("available"),
    IN_USE("in-use"),
    INACTIVE("inactive");

    private final String name;

    DeviceState(String name) {
        this.name = name;
    }
}
