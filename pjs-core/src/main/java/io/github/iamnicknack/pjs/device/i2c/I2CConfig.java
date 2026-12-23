package io.github.iamnicknack.pjs.device.i2c;

import io.github.iamnicknack.pjs.model.device.DeviceConfig;
import org.jspecify.annotations.Nullable;

/**
 * Configuration for an I2C bus
 * @param bus the I2C hardware bus number
 * @param id unique identifier for the device
 * @param baudRate the baud rate of the I2C bus (default 100_000, not supported on Raspberry Pi)
 */
public record I2CConfig(
        int bus,
        String id,
        int baudRate
) implements DeviceConfig<I2C> {

    public I2CConfig(int bus, String id) {
        this(bus, id, 100_000);
    }

    @Override
    public String getId() {
        return id;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int bus;
        @Nullable
        private String id;
        private int baudRate = 100_000;

        public Builder bus(int bus) {
            this.bus = bus;
            return this;
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder baudRate(int baudRate) {
            this.baudRate = baudRate;
            return this;
        }

        public I2CConfig build() {
            var id = (this.id != null) ? this.id : String.format("I2CBus-%d", bus);
            return new I2CConfig(bus, id, baudRate);
        }
    }
}
