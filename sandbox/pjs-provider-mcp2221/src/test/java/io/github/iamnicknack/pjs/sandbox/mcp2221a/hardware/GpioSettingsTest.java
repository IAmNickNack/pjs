package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GpioSettingsTest {

    private final List<Boolean> outputValues = List.of(true, false);
    private final List<GpioSettings.Direction> directionValues = List.of(GpioSettings.Direction.OUTPUT, GpioSettings.Direction.INPUT);
    private final List<Integer> modeValues = List.of(0, 1, 2, 3);
    private final List<GpioSettings.Gpio> gpioValues = outputValues.stream()
            .flatMap(output -> directionValues.stream()
                    .flatMap(direction -> modeValues.stream()
                            .map(mode -> new GpioSettings.Gpio(output, direction, mode))
                    )
            )
            .toList();


    @TestFactory
    Stream<DynamicTest> canConvertGpioToByte() {
        return gpioValues.stream()
                .map(gpio -> DynamicTest.dynamicTest(gpio.toString(), () ->
                        assertEquals(gpio, new GpioSettings.Gpio(gpio.intValue())))
                );
    }

    @Test
    void canConvertGpioSettings() {
        var settings = new GpioSettings(
                gpioValues.get(0),
                gpioValues.get(1),
                gpioValues.get(2),
                gpioValues.get(3)
        );

        var payload = new HidDevice.CommandPayload().insertAtOffset(settings.toByteArray(), 4);
        var newSettings = GpioSettings.fromPayload(payload, 4);
        assertEquals(settings, newSettings);
    }
}
