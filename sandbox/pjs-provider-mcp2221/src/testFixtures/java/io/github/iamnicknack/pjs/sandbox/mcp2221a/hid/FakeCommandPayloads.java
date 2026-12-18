package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

public class FakeCommandPayloads {

    public static HidDevice.CommandPayload success() {
        return HidDevice.CommandPayload.of(new byte[]{(byte) 0});
    }

    public static HidDevice.CommandPayload status(int statusCode) {
        return HidDevice.CommandPayload.of(new byte[]{0, (byte) statusCode});
    }
}
