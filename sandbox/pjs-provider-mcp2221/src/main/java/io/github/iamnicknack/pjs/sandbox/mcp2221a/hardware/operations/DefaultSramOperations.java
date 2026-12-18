package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.GpioSettings;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.SramSettings;

public class DefaultSramOperations implements Mcp2221a.SramOperations {

    private final Mcp2221a device;

    public DefaultSramOperations(Mcp2221a device) {
        this.device = device;
    }

    @Override
    public void setInterruptDetection(EdgeDetection edgeDetection) {
        // call this outside send command so as not to be reentrant
        var currentSettings = device.getSramSettings();

        device.sendCommand(Mcp2221a.Command.SET_SRAM_SETTINGS, data -> {
            // set DAC and ADC references to zero
            // set DAC reference voltage to VDD
            data[3] = (byte) 0b1000_0001;
            // set ADC reference voltage to VDD
            data[5] = (byte) 0b1000_0001;

            // enable interrupt on change
            // alter GPIO configurations
            data[7] = (byte) 0b1000_0000;
            // GP0
            data[8] = (byte) currentSettings.gpioSettings().gpio0().intValue();
            // enable mode 4 (IOC) on GP1
            data[9] = (byte) 0b0000_1100;
            // GP2
            data[10] = (byte) currentSettings.gpioSettings().gpio2().intValue();
            // GP3
            data[11] = (byte) currentSettings.gpioSettings().gpio3().intValue();

            // enable edge detection
            // base mask with value bits set + clear flag
            var edgeDetectionMask = 0b1001_0101;
            // configure enable bits
            if (edgeDetection == EdgeDetection.RISING) {
                edgeDetectionMask |= 0b0000_1000;
            } else if (edgeDetection == EdgeDetection.FALLING) {
                edgeDetectionMask |= 0b0000_0010;
            } else if (edgeDetection == EdgeDetection.BOTH) {
                edgeDetectionMask |= 0b0000_1010;
            }

            data[6] = (byte) edgeDetectionMask;
        });
    }

    @Override
    public void clearInterrupt() {
        device.sendCommand(Mcp2221a.Command.SET_SRAM_SETTINGS, data -> {
            // clear interrupt flag
            data[6] = (byte) 0b1000_0001;
        });
    }

    @Override
    public void configureGpio(GpioSettings settings) {
        device.sendCommand(Mcp2221a.Command.SET_SRAM_SETTINGS, data -> {
            // configure GPIO settings
            data[7] = (byte) 0b1000_0000;
            data[8] = (byte) settings.gpio0().intValue();
            data[9] = (byte) settings.gpio1().intValue();
            data[10] = (byte) settings.gpio2().intValue();
            data[11] = (byte) settings.gpio3().intValue();
        });
    }

    @Override
    public SramSettings readSettings() {
        var payload = device.sendCommand(Mcp2221a.Command.GET_SRAM_SETTINGS);
        return SramSettings.fromReadResponsePayload(payload);
    }
}
