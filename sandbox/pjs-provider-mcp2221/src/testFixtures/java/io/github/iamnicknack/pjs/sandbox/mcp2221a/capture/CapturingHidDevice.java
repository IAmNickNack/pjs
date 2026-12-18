package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * {@link HidDevice} wrapper that captures all HID traffic to a file.
 */
public class CapturingHidDevice extends HidDevice.Delegate {

    private final Logger logger = LoggerFactory.getLogger(CapturingHidDevice.class);

    private final Path filePath;
    private final List<HidCapture> hidCaptures = new ArrayList<>();
    private final Deque<HidDevice.CommandPayload> lastWritten = new ArrayDeque<>();
    private final boolean overwriteExisting;

    private boolean closed = false;

    /**
     * Creates a new {@link CapturingHidDevice} that captures all HID traffic to the specified file.
     *
     * @param delegate the delegate {@link HidDevice} to wrap
     * @param filePath the path to the file to capture HID traffic to
     * @param overwriteExisting whether to overwrite the file if it already exists. If false, the capture will be skipped if the file exists.
     */
    public CapturingHidDevice(HidDevice delegate, Path filePath, boolean overwriteExisting) {
        super(delegate);
        this.filePath = filePath;
        this.overwriteExisting = overwriteExisting;
    }

    @Override
    public CommandPayload writeThenRead(CommandPayload buffer) {
        lastWritten.push(buffer);
        try {
            var result = super.writeThenRead(buffer);
            hidCaptures.add(new HidCapture(buffer, result));
            return result;
        } finally {
            lastWritten.pop();
        }
    }

    @Override
    public int write(CommandPayload buffer) {
        if (!lastWritten.contains(buffer)) {
            hidCaptures.add(new HidCapture(buffer));
        }
        return super.write(buffer);
    }

    @Override
    public void close() throws Exception {
        if (closed) return;
        closed = true;

        if (Files.exists(filePath) && !overwriteExisting) {
            logger.warn("Capture file {} already exists. Skipping", filePath);
        }
        else {
            try (var file = Files.newOutputStream(filePath)) {
                logger.info("Writing capture to {}", filePath);
                for (var capture : hidCaptures) {
                    file.write(capture.request().buffer);
                    file.write(capture.response().buffer);
                }
            }
        }

        super.close();
    }

}
