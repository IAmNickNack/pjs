package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * Logging decorator for {@link HidDevice}
 */
public class LoggingHidDevice implements HidDevice {

    private final Logger logger = LoggerFactory.getLogger(LoggingHidDevice.class);
    private final HidDevice delegate;

    public LoggingHidDevice(HidDevice delegate) {
        this.delegate = delegate;
    }

    @Override
    public CommandPayload read() {
        var payload = delegate.read();
        logRead(payload);
        return payload;
    }

    @Override
    public int write(CommandPayload buffer) {
        logWrite(buffer);
        return delegate.write(buffer);
    }

    @Override
    public CommandPayload writeThenRead(CommandPayload buffer) {
        logWrite(buffer);
        var result = delegate.writeThenRead(buffer);
        logRead(result);
        return result;
    }

    private void logRead(CommandPayload payload) {
        var command = Mcp2221a.Command.valueOf(payload.buffer[0]);
        if (logger.isDebugEnabled()) {
            var payloadBytes = Arrays.copyOfRange(payload.buffer, 0, command.responseLength);
            logger.debug("Read from HID device : {}, {}", command, byteArrayToHexString(payloadBytes));
        } else {
            logger.info("Read from HID device : {}", command);
        }
    }

    private void logWrite(CommandPayload buffer) {
        var command = Mcp2221a.Command.valueOf(buffer.buffer[0]);

        if (logger.isDebugEnabled()) {
            var payload = Arrays.copyOfRange(buffer.buffer, 0, command.commandLength);
            logger.debug("Writing to HID device: {}, {}", command, byteArrayToHexString(payload));
        } else {
            logger.info("Writing to HID device: {}", command);
        }
    }

    @Override
    public void close() throws Exception {
        logger.info("Closing HID device");
        delegate.close();
    }


    private static String byteArrayToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder("[");
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 1); // Remove trailing space
        }
        sb.append("]");
        return sb.toString();
    }
}
