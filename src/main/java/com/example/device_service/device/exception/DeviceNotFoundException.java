package com.example.device_service.device.exception;

public class DeviceNotFoundException extends RuntimeException {
  public DeviceNotFoundException(String message) {
    super(message);
  }
}
