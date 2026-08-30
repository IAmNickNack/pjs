package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import java.util.function.Supplier;

/**
 * A fake implementation of a HID device for testing purposes. This can be extended to simulate specific behaviours
 * of a HID device without requiring actual hardware.
 */
public class FakeHidDevice implements HidDevice {

    public static FakeHidDevice ofRead(Supplier<CommandPayload> readSupplier) {
        return new FakeHidDevice() {
            @Override
            public CommandPayload read() {
                return readSupplier.get();
            }
        };
    }

    @Override
    public CommandPayload read() {
        return CommandPayload.of(new byte[0]);
    }

    @Override
    public int write(CommandPayload buffer) {
        return buffer.buffer.length;
    }

    @Override
    public CommandPayload writeThenRead(CommandPayload buffer) {
        return read();
    }

    @Override
    public void close() {
        // no-op
    }
}
