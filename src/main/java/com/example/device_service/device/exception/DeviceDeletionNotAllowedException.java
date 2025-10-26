package com.example.device_service.device.exception;

public class DeviceDeletionNotAllowedException extends RuntimeException {
  public DeviceDeletionNotAllowedException(String message) {
    super(message);
  }
}
