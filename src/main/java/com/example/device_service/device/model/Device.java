package com.example.device_service.device.model;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "devices")
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE devices SET deleted = true WHERE id=?")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceState state;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "creation_time", nullable = false, updatable = false)
    private OffsetDateTime creationTime;

    @Column(name = "updated_time", nullable = false)
    private OffsetDateTime updatedTime;

    public Device(String name, String brand, DeviceState state) {
        this.name = name;
        this.brand = brand;
        this.state = state;
    }

    @PrePersist
    void setCreationTime() {
        if (creationTime == null) {
            creationTime = OffsetDateTime.now();
        }

        updatedTime = OffsetDateTime.now();
    }
}
