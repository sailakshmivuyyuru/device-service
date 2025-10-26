package com.example.device_service.device.exception;

public class DeviceInUseModificationException extends RuntimeException {
  public DeviceInUseModificationException(String message) {
    super(message);
  }
}
