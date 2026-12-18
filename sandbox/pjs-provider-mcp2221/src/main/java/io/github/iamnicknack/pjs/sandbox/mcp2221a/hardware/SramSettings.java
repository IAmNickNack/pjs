package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

public record SramSettings(
        ChipSettings chipSettings,
        GpioSettings gpioSettings
) {

    public static SramSettings fromReadResponsePayload(HidDevice.CommandPayload payload) {
        return new SramSettings(
                ChipSettings.fromPayload(payload, 4),
                GpioSettings.fromPayload(payload, 22)
        );
    }
}
