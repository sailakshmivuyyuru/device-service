package com.example.device_service.device.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.device_service.device.api.dto.DeviceCreateRequest;
import com.example.device_service.device.api.dto.DevicePatchRequest;
import com.example.device_service.device.api.dto.DeviceResponse;
import com.example.device_service.device.api.dto.DeviceUpdateRequest;
import com.example.device_service.device.exception.DeviceInUseModificationException;
import com.example.device_service.device.exception.DeviceNotFoundException;
import com.example.device_service.device.model.DeviceState;
import com.example.device_service.device.service.DeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DeviceController.class)
class DeviceControllerIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private DeviceService deviceService;

  @Test
  void createDevice_returnsCreatedResponse() throws Exception {
    UUID id = UUID.randomUUID();
    DeviceCreateRequest request =
        new DeviceCreateRequest("Smartphone", "Random Brand", DeviceState.AVAILABLE);
    DeviceResponse response =
        new DeviceResponse(
            id, request.name(), request.brand(), request.state(), OffsetDateTime.now());

    when(deviceService.create(eq(request))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/devices/" + id))
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.name").value("Smartphone"))
        .andExpect(jsonPath("$.brand").value("Random Brand"))
        .andExpect(jsonPath("$.state").value(DeviceState.AVAILABLE.name()));

    verify(deviceService).create(eq(request));
  }

  @Test
  void getDevice_returnsResponseBody() throws Exception {
    UUID id = UUID.randomUUID();
    DeviceResponse response =
        new DeviceResponse(id, "Laptop", "Random Brand", DeviceState.IN_USE, OffsetDateTime.now());
    when(deviceService.get(id)).thenReturn(response);

    mockMvc
        .perform(get("/api/devices/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.name").value("Laptop"))
        .andExpect(jsonPath("$.state").value(DeviceState.IN_USE.name()));

    verify(deviceService).get(id);
  }

  @Test
  void getDevices_withBrandAndStateUsesCombinedLookup() throws Exception {
    DeviceResponse response =
        new DeviceResponse(
            UUID.randomUUID(),
            "Laptop",
            "Random Brand",
            DeviceState.INACTIVE,
            OffsetDateTime.now());
    when(deviceService.getByBrandAndState("Random Brand", DeviceState.INACTIVE))
        .thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/devices").param("brand", "Random Brand").param("state", "INACTIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].state").value(DeviceState.INACTIVE.name()));

    verify(deviceService).getByBrandAndState("Random Brand", DeviceState.INACTIVE);
  }

  @Test
  void getDevices_withBrandOnlyUsesBrandLookup() throws Exception {
    DeviceResponse response =
        new DeviceResponse(
            UUID.randomUUID(),
            "Tablet",
            "Random Brand",
            DeviceState.AVAILABLE,
            OffsetDateTime.now());
    when(deviceService.getByBrand("Random Brand")).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/devices").param("brand", "Random Brand"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].brand").value("Random Brand"));

    verify(deviceService).getByBrand("Random Brand");
  }

  @Test
  void getDevices_withStateOnlyUsesStateLookup() throws Exception {
    DeviceResponse response =
        new DeviceResponse(
            UUID.randomUUID(),
            "Tablet",
            "Random Brand",
            DeviceState.AVAILABLE,
            OffsetDateTime.now());
    when(deviceService.getByState(DeviceState.AVAILABLE)).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/devices").param("state", "AVAILABLE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].state").value(DeviceState.AVAILABLE.name()));

    verify(deviceService).getByState(DeviceState.AVAILABLE);
  }

  @Test
  void getDevices_withoutFiltersReturnsAll() throws Exception {
    DeviceResponse response =
        new DeviceResponse(
            UUID.randomUUID(),
            "Tablet",
            "Random Brand",
            DeviceState.AVAILABLE,
            OffsetDateTime.now());
    when(deviceService.getAll()).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/devices"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].name").value(equalTo("Tablet")));

    verify(deviceService).getAll();
  }

  @Test
  void updateDevice_returnsUpdatedResource() throws Exception {
    UUID id = UUID.randomUUID();
    DeviceUpdateRequest request =
        new DeviceUpdateRequest("Laptop", "Random Brand", DeviceState.IN_USE);
    DeviceResponse response =
        new DeviceResponse(id, "Laptop", "Random Brand", DeviceState.IN_USE, OffsetDateTime.now());
    when(deviceService.update(eq(id), eq(request))).thenReturn(response);

    mockMvc
        .perform(
            put("/api/devices/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.name").value("Laptop"))
        .andExpect(jsonPath("$.state").value(DeviceState.IN_USE.name()));

    verify(deviceService).update(eq(id), eq(request));
  }

  @Test
  void patchDevice_returnsPatchedResource() throws Exception {
    UUID id = UUID.randomUUID();
    DevicePatchRequest request = new DevicePatchRequest("Laptop", null, DeviceState.AVAILABLE);
    DeviceResponse response =
        new DeviceResponse(
            id, "Laptop", "Random Brand", DeviceState.AVAILABLE, OffsetDateTime.now());
    when(deviceService.patch(eq(id), eq(request))).thenReturn(response);

    mockMvc
        .perform(
            patch("/api/devices/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id.toString()))
        .andExpect(jsonPath("$.name").value("Laptop"))
        .andExpect(jsonPath("$.state").value(DeviceState.AVAILABLE.name()));

    verify(deviceService).patch(eq(id), eq(request));
  }

  @Test
  void deleteDevice_returnsNoContent() throws Exception {
    UUID id = UUID.randomUUID();

    mockMvc.perform(delete("/api/devices/{id}", id)).andExpect(status().isNoContent());

    verify(deviceService).delete(id);
  }

  @Test
  void createDevice_returnsBadRequestWhenValidationFails() throws Exception {
    mockMvc
        .perform(post("/api/devices").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.details", hasSize(3)));

    verify(deviceService, never()).create(any());
  }

  @Test
  void patchDevice_returnsConflictWhenDeviceInUse() throws Exception {
    UUID id = UUID.randomUUID();
    DevicePatchRequest request = new DevicePatchRequest("Laptop", null, DeviceState.AVAILABLE);
    when(deviceService.patch(eq(id), eq(request)))
        .thenThrow(new DeviceInUseModificationException("Device in use"));

    mockMvc
        .perform(
            patch("/api/devices/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").value("Device in use"));
  }

  @Test
  void deleteDevice_returnsNotFoundWhenMissing() throws Exception {
    UUID id = UUID.randomUUID();
    doThrow(new DeviceNotFoundException("Missing")).when(deviceService).delete(id);

    mockMvc
        .perform(delete("/api/devices/{id}", id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Missing"));
  }
}
