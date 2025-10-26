package com.example.device_service.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
  private OffsetDateTime creationTime;

  @BeforeEach
  void setUp() {
    createRequest = new DeviceCreateRequest("Device Name", "Random Brand", DeviceState.AVAILABLE);
    entity = new Device("Device Name", "Random Brand", DeviceState.AVAILABLE);
    savedEntity = new Device("Device Name", "Random Brand", DeviceState.AVAILABLE);
    savedEntity.setId(UUID.randomUUID());
    creationTime = OffsetDateTime.now().minusDays(1);
    savedEntity.setCreationTime(creationTime);
    entity.setCreationTime(creationTime);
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
    when(repository.findByBrandIgnoreCaseAndStateAndDeletedFalse(
            "Random Brand", DeviceState.AVAILABLE))
        .thenReturn(List.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(response);

    List<DeviceResponse> result =
        service.getByBrandAndState("  Random Brand ", DeviceState.AVAILABLE);

    assertThat(result).containsExactly(response);

    ArgumentCaptor<String> brandCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<DeviceState> stateCaptor = ArgumentCaptor.forClass(DeviceState.class);
    verify(repository)
        .findByBrandIgnoreCaseAndStateAndDeletedFalse(brandCaptor.capture(), stateCaptor.capture());
    assertThat(brandCaptor.getValue()).isEqualTo("Random Brand");
    assertThat(stateCaptor.getValue()).isEqualTo(DeviceState.AVAILABLE);
  }

  @Test
  void update_replacesFields_whenDeviceNotInUse() {
    DeviceUpdateRequest updateRequest =
        new DeviceUpdateRequest("New Name", "New Brand", DeviceState.INACTIVE);
    DeviceResponse updatedResponse =
        new DeviceResponse(
            savedEntity.getId(),
            "New Name",
            "New Brand",
            DeviceState.INACTIVE,
            savedEntity.getCreationTime());

    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(updatedResponse);

    DeviceResponse result = service.update(savedEntity.getId(), updateRequest);

    assertThat(result).isEqualTo(updatedResponse);
    verify(mapper).applyFullUpdate(savedEntity, updateRequest);
    assertThat(savedEntity.getCreationTime()).isEqualTo(creationTime);
  }

  @Test
  void update_throwsWhenChangingNameWhileInUse() {
    savedEntity.setState(DeviceState.IN_USE);
    DeviceUpdateRequest updateRequest =
        new DeviceUpdateRequest("Different Name", savedEntity.getBrand(), DeviceState.IN_USE);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.update(savedEntity.getId(), updateRequest))
        .isInstanceOf(DeviceInUseModificationException.class);

    verify(mapper, never()).applyFullUpdate(any(Device.class), any());
  }

  @Test
  void update_throwsWhenChangingBrandWhileInUse() {
    savedEntity.setState(DeviceState.IN_USE);
    DeviceUpdateRequest updateRequest =
        new DeviceUpdateRequest(savedEntity.getName(), "Different Brand", DeviceState.IN_USE);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.update(savedEntity.getId(), updateRequest))
        .isInstanceOf(DeviceInUseModificationException.class);

    verify(mapper, never()).applyFullUpdate(any(Device.class), any());
  }

  @Test
  void patch_updatesSpecifiedFields() {
    DevicePatchRequest patchRequest =
        new DevicePatchRequest("Updated Name", null, DeviceState.INACTIVE);
    DeviceResponse patchedResponse =
        new DeviceResponse(
            savedEntity.getId(),
            "Updated Name",
            savedEntity.getBrand(),
            DeviceState.INACTIVE,
            savedEntity.getCreationTime());
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));
    when(mapper.toResponse(savedEntity)).thenReturn(patchedResponse);

    DeviceResponse result = service.patch(savedEntity.getId(), patchRequest);

    assertThat(result).isEqualTo(patchedResponse);
    verify(mapper).applyPartialUpdate(savedEntity, patchRequest);
    assertThat(savedEntity.getCreationTime()).isEqualTo(creationTime);
  }

  @Test
  void patch_throwsIllegalArgument_whenBlankNameProvided() {
    DevicePatchRequest patchRequest = new DevicePatchRequest("  ", null, null);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.patch(savedEntity.getId(), patchRequest))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Device name cannot be blank");

    verify(mapper, never()).applyPartialUpdate(any(Device.class), any());
  }

  @Test
  void patch_throwsIllegalArgument_whenBlankBrandProvided() {
    DevicePatchRequest patchRequest = new DevicePatchRequest(null, "   ", null);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.patch(savedEntity.getId(), patchRequest))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Device brand cannot be blank");

    verify(mapper, never()).applyPartialUpdate(any(Device.class), any());
  }

  @Test
  void patch_throwsWhenChangingNameWhileInUse() {
    savedEntity.setState(DeviceState.IN_USE);
    DevicePatchRequest patchRequest = new DevicePatchRequest("Another Name", null, null);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.patch(savedEntity.getId(), patchRequest))
        .isInstanceOf(DeviceInUseModificationException.class);

    verify(mapper, never()).applyPartialUpdate(any(Device.class), any());
  }

  @Test
  void patch_throwsWhenChangingBrandWhileInUse() {
    savedEntity.setState(DeviceState.IN_USE);
    DevicePatchRequest patchRequest = new DevicePatchRequest(null, "Different Brand", null);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.patch(savedEntity.getId(), patchRequest))
        .isInstanceOf(DeviceInUseModificationException.class);

    verify(mapper, never()).applyPartialUpdate(any(Device.class), any());
  }

  @Test
  void delete_marksDeviceAsDeleted_whenNotInUse() {
    savedEntity.setState(DeviceState.AVAILABLE);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    service.delete(savedEntity.getId());

    assertThat(savedEntity.isDeleted()).isTrue();
  }

  @Test
  void delete_throwsWhenDeviceInUse() {
    savedEntity.setState(DeviceState.IN_USE);
    when(repository.findByIdAndDeletedFalse(savedEntity.getId()))
        .thenReturn(Optional.of(savedEntity));

    assertThatThrownBy(() -> service.delete(savedEntity.getId()))
        .isInstanceOf(DeviceDeletionNotAllowedException.class);
  }
}
