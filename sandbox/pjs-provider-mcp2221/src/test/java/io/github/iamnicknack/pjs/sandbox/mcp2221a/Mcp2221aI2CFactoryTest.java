package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.device.gpio.GpioPortConfig;
import io.github.iamnicknack.pjs.device.gpio.GpioPortMode;
import io.github.iamnicknack.pjs.device.i2c.I2CConfig;
import io.github.iamnicknack.pjs.model.device.DeviceRegistry;
import io.github.iamnicknack.pjs.sandbox.device.mcp.Mcp23x08;
import io.github.iamnicknack.pjs.sandbox.device.mcp.register.McpI2CRegisterFactory;
import io.github.iamnicknack.pjs.sandbox.device.sh1106.Sh1106Operations;
import io.github.iamnicknack.pjs.sandbox.device.sh1106.TextOperations;
import io.github.iamnicknack.pjs.sandbox.device.sh1106.impl.DefaultSh1106Driver;
import io.github.iamnicknack.pjs.sandbox.device.sh1106.impl.DirtyTrackingDisplayBuffer;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.CaptureOptions;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.Mcp2221ReplayExtension;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

//@ExtendWith(Mcp2221CaptureExtension.class)
@ExtendWith(Mcp2221ReplayExtension.class)
@CaptureOptions(loggingEnabled = true, overwriteExisting = false)
class Mcp2221aI2CFactoryTest {

    @Test
    @Disabled
    void doReset(Mcp2221a mcp) {
        mcp.reset();
    }

    @Test
    void mcp23x08_gpio(DeviceRegistry registry) {
        var port = registry.create(GpioPortConfig.builder()
                .id("reset-pin")
                .pin(0)
                .portMode(GpioPortMode.OUTPUT)
                .build()
        );
        port.write(1);
        port.write(0);
        port.write(1);

        var i2c = registry.create(I2CConfig.builder()
                .id("mcp-i2c")
                .bus(0)
                .build()
        );

        var registerFactory = new McpI2CRegisterFactory(i2c, 0x20);
        try (var device = new Mcp23x08(registerFactory)) {
            device.iodir.write(0);
            device.gpio.write(0x55);
            assertEquals(0x55, device.gpio.read());
        } catch (Exception e) {
            Assertions.fail(e);
        }
    }

    @Test
    void mcp23x08_allPorts(DeviceRegistry registry) {
        var port = registry.create(GpioPortConfig.builder()
                .id("reset-pin")
                .pin(0)
                .portMode(GpioPortMode.OUTPUT)
                .build()
        );
        port.write(1);
        port.write(0);
        port.write(1);

        var i2c = registry.create(I2CConfig.builder()
                .id("mcp-i2c")
                .bus(0)
                .build()
        );

        var registerFactory = new McpI2CRegisterFactory(i2c, 0x20);
        try (var device = new Mcp23x08(registerFactory)) {
            var state = device.read();
            System.out.println(state);
        } catch (Exception e) {
            Assertions.fail(e);
        }
    }

    @Test
    void sh1106_oled(DeviceRegistry registry) {
        var i2c = registry.create(I2CConfig.builder()
                .id("sh1106-i2c")
                .bus(0)
                .build()
        );

        var driver = new DefaultSh1106Driver(i2c, 0x3c);
        var displayOperations = Sh1106Operations.withMaxDataLength(driver, 48);

        displayOperations.init();
        displayOperations.clear();
        displayOperations.displayOn();

        var displayBuffer = new DirtyTrackingDisplayBuffer(16);
        var textOperations = TextOperations.create(displayBuffer);
        textOperations.drawText(3, 0, "012345678901234567890");
        displayBuffer.copyTo(displayOperations);
    }
}
