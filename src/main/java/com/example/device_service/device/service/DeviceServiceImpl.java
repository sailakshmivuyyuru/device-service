package com.example.device_service.device.service;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DevicePatchRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.api.dto.DeviceUpdateRequest;
import com.example.device_service.device.exception.DeviceDeletionNotAllowedException;
import com.example.device_service.device.exception.DeviceInUseModificationException;
import com.example.device_service.device.exception.DeviceNotFoundException;
import com.example.device_service.device.model.Device;
import com.example.device_service.device.model.DeviceState;
import com.example.device_service.device.repository.DeviceRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

  private final DeviceRepository repository;
  private final DeviceMapper mapper;

  @Override
  @Transactional
  public DeviceResponse create(DeviceCreateRequest request) {
    Device device = mapper.toEntity(request);
    Device saved = repository.save(device);
    return mapper.toResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public DeviceResponse get(UUID id) {
    return mapper.toResponse(findDevice(id));
  }

  private Device findDevice(UUID id) {
    return repository
        .findByIdAndDeletedFalse(id)
        .orElseThrow(
            () -> new DeviceNotFoundException("Device with id %s not found".formatted(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<DeviceResponse> getAll() {
    return repository.findAllByDeletedFalse().stream().map(mapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<DeviceResponse> getByBrand(String brand) {
    return repository.findByBrandIgnoreCaseAndDeletedFalse(brand.trim()).stream().map(mapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<DeviceResponse> getByState(DeviceState state) {
    return repository.findByStateAndDeletedFalse(state).stream().map(mapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<DeviceResponse> getByBrandAndState(String brand, DeviceState state) {
    return repository
            .findByBrandIgnoreCaseAndStateAndDeletedFalse(brand.trim(), state)
            .stream()
            .map(mapper::toResponse)
            .toList();
  }

  @Override
  @Transactional
  public DeviceResponse update(UUID id, DeviceUpdateRequest request) {
    Device device = findDevice(id);
    enforceInUseUpdateRules(device, request.name(), request.brand());
    mapper.applyFullUpdate(device, request);
    return mapper.toResponse(device);
  }

  @Override
  @Transactional
  public DeviceResponse patch(UUID id, DevicePatchRequest request) {
    Device device = findDevice(id);
    validatePatchRequest(request);
    if (request.name() != null || request.brand() != null) {
      enforceInUseUpdateRules(device, request.name(), request.brand());
    }
    mapper.applyPartialUpdate(device, request);
    return mapper.toResponse(device);
  }

  @Override
  @Transactional
  public void delete(UUID id) {
    Device device = findDevice(id);
    if (device.getState() == DeviceState.IN_USE) {
      throw new DeviceDeletionNotAllowedException("Cannot delete a device that is currently in use.");
    }
    device.setDeleted(true);
  }

  private void enforceInUseUpdateRules(Device device, String newName, String newBrand) {
    if (device.getState() == DeviceState.IN_USE) {
      boolean nameChanged = newName != null && !device.getName().equals(newName.trim());
      boolean brandChanged = newBrand != null && !device.getBrand().equals(newBrand.trim());
      if (nameChanged || brandChanged) {
        throw new DeviceInUseModificationException(
                "Name and brand cannot be changed while the device is in use.");
      }
    }
  }

  private void validatePatchRequest(DevicePatchRequest request) {
    if (request.name() != null && request.name().isBlank()) {
      throw new IllegalArgumentException("Device name cannot be blank");
    }

    if (request.brand() != null && request.brand().isBlank()) {
      throw new IllegalArgumentException("Device brand cannot be blank");
    }
  }
}
