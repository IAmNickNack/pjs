package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import org.hid4java.jna.HidApi;
import org.hid4java.jna.HidDeviceStructure;

/**
 * Implementation of the HidDevice interface that delegates to a HidDeviceStructure.
 */
class DefaultHidDevice implements HidDevice {

    private final HidDeviceStructure delegate;

    DefaultHidDevice(HidDeviceStructure delegate) {
        this.delegate = delegate;
    }

    @Override
    public synchronized CommandPayload read() {
        CommandPayload payload = new CommandPayload();
        HidApi.read(delegate, payload.buffer);
        return payload;
    }

    @Override
    public synchronized int write(CommandPayload buffer) {
        return HidApi.write(delegate, buffer.buffer, buffer.buffer.length, (byte) 0);
    }

    @Override
    public synchronized CommandPayload writeThenRead(CommandPayload buffer) {
        var writeResult = write(buffer);
        if (writeResult < 0) {
            throw new RuntimeException("Failed to write to HID device: " + writeResult);
        }

        var readResult = read();
        if (readResult.buffer[0] != buffer.buffer[0]) {
            throw new RuntimeException("Mismatched response from HID device: expected " + buffer.buffer[0] + " but got " + readResult.buffer[0]);
        }

        return readResult;
    }

    @Override
    public void close() {
        HidApi.close(delegate);
    }
}
