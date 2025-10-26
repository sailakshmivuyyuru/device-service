package com.example.device_service.device.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.sql.SQLException;
import java.util.Arrays;
import org.postgresql.util.PGobject;

@Converter(autoApply = true)
public class DeviceStateConverter implements AttributeConverter<DeviceState, Object> {

    @Override
    public Object convertToDatabaseColumn(DeviceState attribute) {
        if (attribute == null) {
            return null;
        }
        PGobject pgObject = new PGobject();
        pgObject.setType("device_state_enum");
        try {
            pgObject.setValue(attribute.getName());
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to map device state", ex);
        }
        return pgObject;
    }

    @Override
    public DeviceState convertToEntityAttribute(Object dbData) {
        if (dbData == null) {
            return null;
        }
        String value = dbData instanceof PGobject pgObject ? pgObject.getValue() : dbData.toString();
        return Arrays.stream(DeviceState.values())
                .filter(state -> state.getName().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown device state: " + value));
    }
}
