-- Indexes covering DeviceRepository query patterns

-- case-insensitive brand lookups for active devices
CREATE INDEX IF NOT EXISTS idx_devices_lower_brand_not_deleted
    ON devices ((LOWER(brand)))
    WHERE deleted = FALSE;

-- state-based filters for active devices
CREATE INDEX IF NOT EXISTS idx_devices_state_not_deleted
    ON devices (state)
    WHERE deleted = FALSE;
