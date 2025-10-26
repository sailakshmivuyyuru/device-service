package com.example.device_service.device.repository;

import com.example.device_service.device.model.Device;
import com.example.device_service.device.model.DeviceState;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {
  Optional<Device> findByIdAndDeletedFalse(UUID id);

  List<Device> findAllByDeletedFalse();

  List<Device> findByBrandIgnoreCaseAndDeletedFalse(String brand);

  List<Device> findByStateAndDeletedFalse(DeviceState state);

  List<Device> findByBrandIgnoreCaseAndStateAndDeletedFalse(String brand, DeviceState state);
}
