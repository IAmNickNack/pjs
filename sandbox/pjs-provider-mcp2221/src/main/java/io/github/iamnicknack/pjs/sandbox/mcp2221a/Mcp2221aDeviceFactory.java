package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.device.gpio.GpioPortConfig;
import io.github.iamnicknack.pjs.device.i2c.I2CConfig;
import io.github.iamnicknack.pjs.model.device.Device;
import io.github.iamnicknack.pjs.model.device.DeviceConfig;
import io.github.iamnicknack.pjs.model.device.GenericDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;

public class Mcp2221aDeviceFactory implements GenericDeviceFactory {

    private final Mcp2221a device;
    private final GenericDeviceFactory factory;

    public Mcp2221aDeviceFactory(Mcp2221a device) {
        this.device = device;
        this.factory = GenericDeviceFactory.builder()
                .factory(new Mcp2221aPortFactory(device), GpioPortConfig.class)
                .factory(new Mcp2221aI2CFactory(device), I2CConfig.class)
                .build();
    }

    @Override
    public <T extends Device<T>, V extends DeviceConfig<T>> T create(V config) {
        return factory.create(config);
    }

    @Override
    public void close() {
        try {
            device.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
