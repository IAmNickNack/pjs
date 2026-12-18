package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.DefaultHidDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceInfo;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.LoggingHidDevice;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Collections;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A JUnit 5 extension that provides a Mcp2221a instance to test methods, and captures all HID communication to a file
 * for later replay.
 */
public final class Mcp2221CaptureExtension extends Mcp2221ExtensionBase {

    private final Logger logger = LoggerFactory.getLogger(Mcp2221CaptureExtension.class);

    @Override
    protected HidDeviceFactory getHidDeviceFactory() {
        return new CapturingHidDeviceFactory(new DefaultHidDeviceFactory());
    }

    @Override
    protected HidCaptureIterable getHidCaptureIterable() {
        return withContext((parameterContext, extensionContext) -> {
            logger.debug("Cannot provide HidCaptureIterable for parameter {} in test {} because capture file is not available during capture mode",
                    parameterContext.getParameter().getName(),
                    extensionContext.getDisplayName()
            );
            return Collections::emptyIterator;
        });
    }

    /**
     * Function to resolve the path for a capture file. By default, it resolves to "src/test/resources/captures/{filename}",
     * but can be overridden by the @CaptureDir annotation on the test class.
     */
    private Function<String, Path> resourceResolver = filename -> Path.of("src/test/resources/captures", filename);

    /**
     * Function to create a HidDevice from an InputStream. By default, it creates a CapturingHidDevice, but can be
     * overridden by the @CaptureLogging annotation on the test class to wrap it in a LoggingHidDevice.
     */
    private BiFunction<HidDevice, Path, HidDevice> deviceFactory = (device, path) -> new CapturingHidDevice(device, path, false);

    @Override
    public void postProcessTestInstance(Object testInstance, ExtensionContext context) {
        /*
         * If the test class is annotated with @CaptureOptions, override the resourceResolver to use the specified directory.
         */
        context.getTestClass()
                .map(c -> c.getAnnotation(CaptureOptions.class))
                .map(CaptureOptions::captureDirectory)
                .filter(s -> !s.isBlank())
                .ifPresent(s -> {
                    Path path = Path.of(s);
                    if (!path.toFile().exists() && !path.toFile().mkdirs()) {
                        throw new IllegalStateException("Failed to create capture directory: " + s);
                    }

                    resourceResolver = filename -> Path.of(s, filename);
                });

        boolean overwriteExisting = context.getTestClass()
                .map(c -> c.getAnnotation(CaptureOptions.class))
                .map(CaptureOptions::overwriteExisting)
                .orElse(false);

        /*
         * If the test class is annotated with @CaptureOptions, override the deviceFactory to wrap the CapturingHidDevice
         */
        context.getTestClass()
                .map(c -> c.getAnnotation(CaptureOptions.class))
                .filter(CaptureOptions::loggingEnabled)
                .ifPresent(_ -> deviceFactory = (device, path) ->
                        new LoggingHidDevice(new CapturingHidDevice(device, path, overwriteExisting))
                );
    }

    /**
     * A HidDeviceFactory that captures HID communication to a file.
     * It wraps the underlying HidDevice and writes all requests and responses to the specified file.
     */
    private class CapturingHidDeviceFactory implements HidDeviceFactory {

        private final HidDeviceFactory hidDeviceFactory;

        public CapturingHidDeviceFactory(HidDeviceFactory hidDeviceFactory) {
            this.hidDeviceFactory = hidDeviceFactory;
        }

        @Override
        public HidDevice open(int vendorId, int productId) {
            return deviceFactory.apply(
                    hidDeviceFactory.open(vendorId, productId),
                    resourceResolver.apply(filenameFromContext())
            );
        }

        @Override
        public Iterable<HidDeviceInfo> enumerateDevices() {
            return hidDeviceFactory.enumerateDevices();
        }
    }
}
