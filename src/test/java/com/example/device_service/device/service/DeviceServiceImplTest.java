package com.example.device_service.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.exception.DeviceNotFoundException;
import com.example.device_service.device.model.Device;
import com.example.device_service.device.model.DeviceState;
import com.example.device_service.device.repository.DeviceRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

  @Mock private DeviceRepository repository;
  @Mock private DeviceMapper mapper;

  @InjectMocks private DeviceServiceImpl service;

  private DeviceCreateRequest createRequest;
  private Device entity;
  private Device savedEntity;
  private DeviceResponse response;

  @BeforeEach
  void setUp() {
    createRequest = new DeviceCreateRequest("Device Name", "Random Brand", DeviceState.AVAILABLE);
    entity = new Device("Device Name", "Random Brand", DeviceState.AVAILABLE);
    savedEntity = new Device("Device Name", "Random Brand", DeviceState.AVAILABLE);
    savedEntity.setId(UUID.randomUUID());
    savedEntity.setCreationTime(OffsetDateTime.now());
    response =
        new DeviceResponse(
            savedEntity.getId(),
            savedEntity.getName(),
            savedEntity.getBrand(),
            savedEntity.getState(),
            savedEntity.getCreationTime());
  }

  @Test
  void create_returnsMappedResponse() {
    when(mapper.toEntity(createRequest)).thenReturn(entity);
    when(repository.save(entity)).thenReturn(savedEntity);
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    DeviceResponse result = service.create(createRequest);

    assertThat(result).isEqualTo(response);
    verify(mapper).toEntity(createRequest);
    verify(repository).save(entity);
    verify(mapper).toResponse(savedEntity);
  }

  @Test
  void get_returnsDeviceResponse_whenDeviceExists() {
    UUID id = savedEntity.getId();
    when(repository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    DeviceResponse result = service.get(id);

    assertThat(result).isEqualTo(response);
    verify(repository).findByIdAndDeletedFalse(id);
    verify(mapper).toResponse(savedEntity);
  }

  @Test
  void get_throwsException_whenDeviceMissing() {
    UUID id = UUID.randomUUID();
    when(repository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.get(id))
        .isInstanceOf(DeviceNotFoundException.class)
        .hasMessageContaining(id.toString());
  }

  @Test
  void getAll_returnsMappedResponses() {
    when(repository.findAllByDeletedFalse()).thenReturn(List.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    List<DeviceResponse> result = service.getAll();

    assertThat(result).containsExactly(response);
    verify(repository).findAllByDeletedFalse();
  }

  @Test
  void getByBrand_trimsInputBeforeLookup() {
    when(repository.findByBrandIgnoreCaseAndDeletedFalse(anyString()))
        .thenReturn(List.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    List<DeviceResponse> result = service.getByBrand("  Random Brand ");

    assertThat(result).containsExactly(response);

    ArgumentCaptor<String> brandCaptor = ArgumentCaptor.forClass(String.class);
    verify(repository).findByBrandIgnoreCaseAndDeletedFalse(brandCaptor.capture());
    assertThat(brandCaptor.getValue()).isEqualTo("Random Brand");
  }

  @Test
  void getByState_delegatesToRepository() {
    when(repository.findByStateAndDeletedFalse(DeviceState.AVAILABLE))
        .thenReturn(List.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    List<DeviceResponse> result = service.getByState(DeviceState.AVAILABLE);

    assertThat(result).containsExactly(response);
    verify(repository).findByStateAndDeletedFalse(DeviceState.AVAILABLE);
  }

  @Test
  void getByBrandAndState_trimsBrandAndDelegates() {
    when(repository.findByBrandIgnoreCaseAndStateAndDeletedFalse("Random Brand", DeviceState.AVAILABLE))
        .thenReturn(List.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    List<DeviceResponse> result = service.getByBrandAndState("  Random Brand ", DeviceState.AVAILABLE);

    assertThat(result).containsExactly(response);

    ArgumentCaptor<String> brandCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<DeviceState> stateCaptor = ArgumentCaptor.forClass(DeviceState.class);
    verify(repository)
        .findByBrandIgnoreCaseAndStateAndDeletedFalse(brandCaptor.capture(), stateCaptor.capture());
    assertThat(brandCaptor.getValue()).isEqualTo("Random Brand");
    assertThat(stateCaptor.getValue()).isEqualTo(DeviceState.AVAILABLE);
  }
}
