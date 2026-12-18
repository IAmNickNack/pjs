package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.logging.LoggingDeviceFactory;
import io.github.iamnicknack.pjs.model.device.DeviceRegistry;
import io.github.iamnicknack.pjs.model.device.GenericDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.factory.HardwareAllocationDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.factory.hardware.HardwareAllocation;
import io.github.iamnicknack.pjs.sandbox.factory.hardware.HardwareAllocationIndex.Line;
import io.github.iamnicknack.pjs.sandbox.factory.hardware.HardwareAllocationIndex.LineType;
import io.github.iamnicknack.pjs.sandbox.factory.line.LineSupplier;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.Mcp2221aDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221aFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceFactory;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.TestInstancePostProcessor;

import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;

abstract sealed class Mcp2221ExtensionBase
        implements ParameterResolver, TestInstancePostProcessor
        permits Mcp2221CaptureExtension, Mcp2221ReplayExtension {

    @Nullable
    private ParameterContext parameterContext;
    @Nullable
    private ExtensionContext extensionContext;

    protected <T> T withContext(BiFunction<ParameterContext, ExtensionContext, T> function) {
        Objects.requireNonNull(parameterContext, "ParameterContext is not set");
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");
        return function.apply(parameterContext, extensionContext);
    }

    /**
     * Gets or creates a Mcp2221a device instance.
     * The device is stored in the ExtensionContext's global store.
     * @return a Mcp2221a instance
     */
    protected Mcp2221a getOrCreateDevice() {
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");

        return extensionContext.getStore(ExtensionContext.Namespace.GLOBAL)
                .computeIfAbsent("device", _ -> getOrCreateMcp2221aFactory().open(), Mcp2221a.class);
    }

    /**
     * Gets or creates a DeviceRegistry that uses the Mcp2221a device.
     * The registry is stored in the ExtensionContext's global store.
     * @return a DeviceRegistry instance that uses the Mcp2221a device
     */
    protected DeviceRegistry getOrCreateRegistry() {
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");

        var lineSupplier = new LineSupplier() {
            @Override
            public Set<Line> lines() {
                return Set.of(
                        new Line(LineType.GPIO, "GPIO", HardwareAllocation.fromOffsets(0, 2, 3), null, null),
                        // i2c line offsets are not actually allocated by the MCP2221
                        new Line(LineType.I2C, "I2C", HardwareAllocation.fromOffsets(), 0, null)
                );
            }
        };

        return extensionContext.getStore(ExtensionContext.Namespace.GLOBAL)
                .computeIfAbsent("registry", _ -> GenericDeviceFactory.builder()
                        .factory(() -> new Mcp2221aDeviceFactory(getOrCreateDevice()))
                        .decorator(factory -> new HardwareAllocationDeviceFactory(factory, lineSupplier))
                        .decorator(LoggingDeviceFactory::new)
                        .build()
                        .asDeviceRegistry(), DeviceRegistry.class);
    }

    /**
     * Gets or creates a HidDeviceFactory that captures or replays HID communication from a file.
     * The factory is stored in the ExtensionContext's global store.
     * @return a HidDeviceFactory instance that captures or replays HID communication from a file
     */
    protected HidDeviceFactory getOrCreateHidDeviceFactory() {
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");
        return extensionContext.getStore(ExtensionContext.Namespace.GLOBAL)
                .computeIfAbsent("hidDeviceFactory", _ -> getHidDeviceFactory(), HidDeviceFactory.class);
    }

    /**
     * Gets or creates a Mcp2221aFactory that uses the HidDeviceFactory.
     * The factory is stored in the ExtensionContext's global store.
     * @return a Mcp2221aFactory instance that uses the HidDeviceFactory
     */
    protected Mcp2221aFactory getOrCreateMcp2221aFactory() {
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");
        return extensionContext.getStore(ExtensionContext.Namespace.GLOBAL)
                .computeIfAbsent("mcp2221aFactory", _ -> Mcp2221aFactory.create(getOrCreateHidDeviceFactory()), Mcp2221aFactory.class);
    }

    /**
     * Derives a filename for the test capture file from the test class and method names.
     * @return a filename string in the format "TestClassName.testMethodName.hid"
     */
    protected String filenameFromContext() {
        Objects.requireNonNull(parameterContext, "ParameterContext is not set");
        Objects.requireNonNull(extensionContext, "ExtensionContext is not set");

        return parameterContext.findAnnotation(CaptureFile.class)
                .map(CaptureFile::value)
                .filter(s -> !s.isBlank())
                .orElseGet(() -> String.format("%s.%s.hid",
                        extensionContext.getRequiredTestClass().getSimpleName(),
                        extensionContext.getRequiredTestMethod().getName()
                ));
    }

    /**
     * Gets a HidDeviceFactory that captures or replays HID communication from a file.
     * @return a HidDeviceFactory instance that captures or replays HID communication from a file
     */
    protected abstract HidDeviceFactory getHidDeviceFactory();

    /**
     * Gets a HidCaptureIterable that provides an iterable of HidCapture objects for the current test.
     * The iterable is used to replay HID communication from a file.
     * @return a HidCaptureIterable instance that provides an iterable of HidCapture objects for the current test
     */
    protected abstract HidCaptureIterable getHidCaptureIterable();

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return Mcp2221a.class.isAssignableFrom(parameterContext.getParameter().getType()) ||
                HidCaptureIterable.class.isAssignableFrom(parameterContext.getParameter().getType()) ||
                DeviceRegistry.class.isAssignableFrom(parameterContext.getParameter().getType());
    }

    @Override
    public @Nullable Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        this.parameterContext = parameterContext;
        this.extensionContext = extensionContext;

        if (HidCaptureIterable.class.isAssignableFrom(parameterContext.getParameter().getType())) {
            return getHidCaptureIterable();
        } else if (DeviceRegistry.class.isAssignableFrom(parameterContext.getParameter().getType())) {
            return getOrCreateRegistry();
        } else if (Mcp2221a.class.isAssignableFrom(parameterContext.getParameter().getType())) {
            return getOrCreateDevice();
        } else {
            return null;
        }
    }

}
