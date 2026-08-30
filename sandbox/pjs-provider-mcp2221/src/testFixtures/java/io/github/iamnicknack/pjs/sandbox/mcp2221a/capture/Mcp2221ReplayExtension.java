package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceInfo;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.LoggingHidDevice;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

/**
 * A JUnit 5 extension that provides a Mcp2221a instance to test methods, and replays all HID communication from a file
 */
public final class Mcp2221ReplayExtension extends Mcp2221ExtensionBase {

    @Override
    protected HidDeviceFactory getHidDeviceFactory() {
        return new ReplayingHidDeviceFactory();
    }

    @Override
    protected HidCaptureIterable getHidCaptureIterable() {
        return HidCaptureIterable.of(resourceLoader.apply(filenameFromContext()));
    }

    /**
     * Function to load a resource file as an InputStream. By default, it loads from the classpath under /captures/,
     * but can be overridden by the @CaptureDir annotation on the test class.
     */
    private Function<String, InputStream> resourceLoader = filename -> {
        InputStream inputStream = getClass().getResourceAsStream("/captures/" + filename);
        if (inputStream == null) {
            throw new RuntimeException("Unable to open file: " + filename);
        }
        return inputStream;
    };

    /**
     * Function to create a HidDevice from an InputStream. By default, it creates a ReplayingHidDevice, but can be
     * overridden by the @CaptureLogging annotation on the test class to wrap it in a LoggingHidDevice.
     */
    private Function<InputStream, HidDevice> deviceForStream = ReplayingHidDevice::new;

    @Override
    public void postProcessTestInstance(Object testInstance, ExtensionContext context) {
        /*
         * If the test class is annotated with @CaptureOptions, override the resourceLoader to load files from that directory.
         */
        context.getTestClass()
                .map(c -> c.getAnnotation(CaptureOptions.class))
                .map(CaptureOptions::captureDirectory)
                .filter(s -> !s.isBlank())
                .ifPresent(s -> resourceLoader = filename -> {
                    try {
                        return Files.newInputStream(Path.of(s, filename));
                    } catch (IOException e) {
                        throw new RuntimeException("Unable to open file: " + filename);
                    }
                });

        /*
        * If the test class is annotated with @CaptureOptions, override the deviceForStream to wrap the ReplayingHidDevice
         */
        context.getTestClass()
                .map(c -> c.getAnnotation(CaptureOptions.class))
                .filter(CaptureOptions::loggingEnabled)
                .ifPresent(_ -> deviceForStream = inputStream ->
                        new LoggingHidDevice(new ReplayingHidDevice(inputStream))
                );
    }

    /**
     * A HidDeviceFactory that replays HID communication from a file.
     * It reads the capture file and returns a ReplayingHidDevice
     */
    private class ReplayingHidDeviceFactory implements HidDeviceFactory {

        @Override
        public HidDevice open(int vendorId, int productId) {
            String filename = filenameFromContext();
            try (var inputStream = resourceLoader.apply(filename)) {
                var buffer = new ByteArrayInputStream(inputStream.readAllBytes());
                return deviceForStream.apply(buffer);
            } catch (IOException e) {
                throw new RuntimeException("Unable to open file: " + filename, e);
            }
        }

        @Override
        public Iterable<HidDeviceInfo> enumerateDevices() {
            return java.util.Collections.emptyList();
        }
    }
}
