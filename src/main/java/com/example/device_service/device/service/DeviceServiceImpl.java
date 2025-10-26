package com.example.device_service.device.service;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.model.Device;
import com.example.device_service.device.repository.DeviceRepository;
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
}
