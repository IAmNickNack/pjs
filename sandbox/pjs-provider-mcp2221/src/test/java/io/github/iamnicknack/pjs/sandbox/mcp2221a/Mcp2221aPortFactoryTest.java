package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.device.gpio.GpioEventMode;
import io.github.iamnicknack.pjs.device.gpio.GpioPortConfig;
import io.github.iamnicknack.pjs.device.gpio.GpioPortMode;
import io.github.iamnicknack.pjs.model.device.DeviceRegistry;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.CaptureOptions;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.Mcp2221ReplayExtension;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.GpioSettings;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

//@ExtendWith(Mcp2221CaptureExtension.class)
@ExtendWith(Mcp2221ReplayExtension.class)
@CaptureOptions(loggingEnabled = true, overwriteExisting = true)
class Mcp2221aPortFactoryTest {

    private final Logger logger = LoggerFactory.getLogger(Mcp2221aPortFactoryTest.class);

    @Test
    void portsStartAsInput(Mcp2221a mcp) {
        logger.info("Validate expected GPIO settings in SRAM");
        var gpioSettings = mcp.getSramSettings().gpioSettings();
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio0().direction());
        assertEquals(0, gpioSettings.gpio0().mode());
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio1().direction());
        assertEquals(4, gpioSettings.gpio1().mode());
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio2().direction());
        assertEquals(0, gpioSettings.gpio2().mode());
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio3().direction());
        assertEquals(0, gpioSettings.gpio3().mode());

        logger.info("Validate expected GPIO settings via command");
        var gpioOperations = mcp.gpioOperations();
        assertEquals(GpioSettings.Direction.INPUT, gpioOperations.getDirection(0));
        assertEquals(GpioSettings.Direction.INPUT, gpioOperations.getDirection(1));
        assertEquals(GpioSettings.Direction.INPUT, gpioOperations.getDirection(2));
        assertEquals(GpioSettings.Direction.INPUT, gpioOperations.getDirection(3));
    }

    @Test
    void canWriteAndReadGpio(DeviceRegistry registry, Mcp2221a mcp) {
        logger.info("Validate expected GPIO settings");
        var gpioSettings = mcp.getSramSettings().gpioSettings();
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio0().direction());
        assertEquals(0, gpioSettings.gpio0().mode());
        assertEquals(GpioSettings.Direction.INPUT, gpioSettings.gpio1().direction());
        assertEquals(0, gpioSettings.gpio2().mode());

        logger.info("Create GPIO ports");
        var outputPort = registry.create(GpioPortConfig.builder()
                .id("gpio-output")
                .pin(0)
                .portMode(GpioPortMode.OUTPUT)
                .build());
        var inputPort = registry.create(GpioPortConfig.builder()
                .id("gpio-input")
                .pin(2)
                .portMode(GpioPortMode.INPUT)
                .build());

        logger.info("Validate GPIO directions");
        var gpioOperations = mcp.gpioOperations();
        assertEquals(GpioSettings.Direction.OUTPUT, gpioOperations.getDirection(0));
        assertEquals(GpioSettings.Direction.INPUT, gpioOperations.getDirection(2));

        logger.info("Validate read/write operations");
        outputPort.write(1);
        assertEquals(1, inputPort.read());
        outputPort.write(0);
        assertEquals(0, inputPort.read());
        outputPort.write(1);
        assertEquals(1, inputPort.read());
        outputPort.write(0);
        assertEquals(0, inputPort.read());
    }

    @Test
    @Disabled("IOC implementation is non-deterministic. This test is not reliable")
    void canInterruptOnChange(DeviceRegistry registry, Mcp2221a mcp) {
        var sramOperations = mcp.sramOperations();
        if (mcp.status().interrupt()) {
            logger.info("*** Clearing interrupt before starting test");
            sramOperations.clearInterrupt();
        }

        logger.info("Create GPIO ports");
        var outputPort = registry.create(GpioPortConfig.builder()
                .id("gpio-output")
                .pin(0)
                .portMode(GpioPortMode.OUTPUT)
                .build());
        var inputPort = registry.create(GpioPortConfig.builder()
                .id("gpio-input")
                .pin(1)
                .portMode(GpioPortMode.INPUT)
                .eventMode(GpioEventMode.RISING)
                .build());

//        var sramOperations = mcp.sramOperations();
        if (mcp.status().interrupt()) {
            logger.info("*** Clearing interrupt before setting values");
            sramOperations.clearInterrupt();
        }

        logger.info("Trigger interrupt by changing output port");
        outputPort.write(0);
        if (mcp.status().interrupt()) {
            logger.info("*** Interrupt detected on falling edge");
            sramOperations.clearInterrupt();
        }
        outputPort.write(1);
        if (mcp.status().interrupt()) {
            logger.info("*** Interrupt detected on rising edge");
            sramOperations.clearInterrupt();
        }
        outputPort.write(0);
        if (mcp.status().interrupt()) {
            logger.info("*** Interrupt detected on falling edge");
            sramOperations.clearInterrupt();
        }
        outputPort.write(1);
        if (mcp.status().interrupt()) {
            logger.info("*** Interrupt detected on rising edge");
            sramOperations.clearInterrupt();
        }
    }
}