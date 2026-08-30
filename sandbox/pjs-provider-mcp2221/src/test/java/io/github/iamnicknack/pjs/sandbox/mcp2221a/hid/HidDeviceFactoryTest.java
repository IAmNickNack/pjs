package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import io.github.iamnicknack.pjs.model.device.DeviceRegistry;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.CaptureOptions;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.Mcp2221CaptureExtension;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.GpioSettings;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221aFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultGpioOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultI2COperations;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@Disabled
@ExtendWith(Mcp2221CaptureExtension.class)
@CaptureOptions(loggingEnabled = false, overwriteExisting = false)
class HidDeviceFactoryTest {

    @Test
    void test() {
        new DefaultHidDeviceFactory().enumerateDevices().forEach(System.out::println);
    }

    static final int VID = 0x04D8;
    static final int PID = 0x00DD;

    @Test
    void readDeviceInfo() throws Exception {
        var factory = Mcp2221aFactory.create();
        try(var device = factory.open(VID, PID)) {
            var flash = device.flashOperations();

            System.out.println(flash.getManufacturer());
            System.out.println(flash.getProduct());
            System.out.println(flash.getSerialNumber());
            System.out.println(flash.getChipSettings());
            System.out.println(flash.getGpioSettings());
            System.out.println(device.status());
        }
    }

    @Test
    void canEnableGpio() throws Exception {
        var factory = Mcp2221aFactory.create();
        try (var device = factory.open(VID, PID)) {
            var flash = device.flashOperations();

            System.out.println(flash.getGpioSettings());

            var newSettings = new GpioSettings(
                    new GpioSettings.Gpio(false, GpioSettings.Direction.INPUT, 0),
                    new GpioSettings.Gpio(false, GpioSettings.Direction.INPUT, 4),
                    new GpioSettings.Gpio(false, GpioSettings.Direction.INPUT, 0),
                    new GpioSettings.Gpio(false, GpioSettings.Direction.INPUT, 0)
            );
            flash.setGpioSettings(newSettings);

            System.out.println(flash.getGpioSettings());
        }
    }

    @Test
    void canSetGpio() throws Exception {
        var factory = Mcp2221aFactory.create();
        try (var device = factory.open(VID, PID)) {
            var operations = new DefaultGpioOperations(device);

            operations.setDirectionMask(0);

            for (int i = 0; i < 16; i++) {
                operations.setGpioMask(i);
                Thread.sleep(500);
            }

            operations.setDirectionMask(0b1111);
        }
    }

    @Test
    void canResetDevice() throws Exception {
        var factory = Mcp2221aFactory.create();
        try(var device = factory.open(VID, PID)) {
            device.reset();
        }
    }

    @Test
    void canWriteI2c() throws Exception {
        var factory = Mcp2221aFactory.create();

        try (var device = factory.open(VID, PID)) {
            var gpioOperations = new DefaultGpioOperations(device);
            var i2cOperations = new DefaultI2COperations(device);
            gpioOperations.setDirectionMask(0, 0b0001);
            gpioOperations.setGpioValue(0, true);
            gpioOperations.setGpioValue(0, false);
            gpioOperations.setGpioValue(0, true);

            i2cOperations.writeData(0x20, new byte[]{0x00, 0x00}, 0, 2);
            for (int i = 0; i <= 255; i++) {
                i2cOperations.writeData(0x20, new byte[]{0x09, (byte) i}, 0, 2);
                Thread.sleep(10);
            }
        }
    }

    @Test
    void canWriteI2cWithDevice(Mcp2221a mcp, DeviceRegistry registry) throws Exception {
        var gpioOperations = new DefaultGpioOperations(mcp);
        var i2cOperations = new DefaultI2COperations(mcp);
        gpioOperations.setDirectionMask(0, 0b0001);
        gpioOperations.setGpioValue(0, true);
        gpioOperations.setGpioValue(0, false);
        gpioOperations.setGpioValue(0, true);

        i2cOperations.writeData(0x20, new byte[]{0x00, 0x00}, 0, 2);
        for (int i = 0; i <= 0x40; i++) {
            i2cOperations.writeData(0x20, new byte[]{0x09, (byte) i}, 0, 2);
            Thread.sleep(10);
        }
    }
}
