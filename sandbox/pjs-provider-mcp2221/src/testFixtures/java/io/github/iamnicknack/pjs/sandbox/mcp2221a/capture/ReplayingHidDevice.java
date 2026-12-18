package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

/**
 * {@link HidDevice} wrapper that replays HID traffic from a file.
 */
public class ReplayingHidDevice implements HidDevice {

    private final Logger logger = LoggerFactory.getLogger(ReplayingHidDevice.class);
    private final InputStream inputStream;
    private final Iterator<HidCapture> captureIterator;

    @Nullable
    private HidCapture currentCapture;

    /**
     * Creates a new {@link ReplayingHidDevice} that replays HID traffic from the specified file.
     *
     * @param filePath the path to the file to replay HID traffic from
     * @throws IOException if an I/O error occurs while opening the file
     */
    public ReplayingHidDevice(Path filePath) throws IOException {
        this(Files.newInputStream(filePath));
    }

    /**
     * Creates a new {@link ReplayingHidDevice} that replays HID traffic from the specified input stream.
     * @param inputStream the input stream to read HID traffic from
     */
    public ReplayingHidDevice(InputStream inputStream) {
        this.inputStream = inputStream;
        this.captureIterator = new HidCapture.HidCaptureFileIterator(inputStream);
    }

    @Override
    public CommandPayload read() {
        if (currentCapture != null) {
            return currentCapture.response();
        } else {
            throw new HidCapture.NoMoreCapturesException();
        }
    }

    @Override
    public int write(CommandPayload buffer) {
        if (captureIterator.hasNext()) {
            currentCapture = captureIterator.next();

            var command = Mcp2221a.Command.valueOf(buffer.buffer[0]);

            for (int i = 0; i < command.commandLength; i++) {
                if (buffer.buffer[i] != currentCapture.request().buffer[i]) {
                    throw new MismatchedCaptureException(currentCapture.request().buffer, buffer.buffer);
                }
            }

            return command.commandLength;
        } else {
            throw new HidCapture.NoMoreCapturesException();
        }
    }

    @Override
    public CommandPayload writeThenRead(CommandPayload buffer) {
        write(buffer);
        return read();
    }

    @Override
    public void close() throws Exception {
        inputStream.close();
    }


    public static class MismatchedCaptureException extends RuntimeException {
        public MismatchedCaptureException(byte[] expected, byte[] actual) {
            super("Mismatched capture: expected " + byteArrayToHexString(expected) + ", got " + byteArrayToHexString(actual));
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
}
