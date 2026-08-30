package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceFactory;

/**
 * Factory interface for creating {@link Mcp2221a} instances.
 */
@FunctionalInterface
public interface Mcp2221aFactory {

    /**
     * Creates a new {@link Mcp2221a} instance.
     * @param vendorId the USB vendor ID
     * @param productId the USB product ID
     * @return a new {@link Mcp2221a} instance
     */
    Mcp2221a open(int vendorId, int productId);

    /**
     * Creates a new {@link Mcp2221a} instance using the default vendor and product IDs.
     * @return a new {@link Mcp2221a} instance
     */
    default Mcp2221a open() {
        return open(Mcp2221a.VID, Mcp2221a.PID);
    }

    /**
     * Creates a new {@link Mcp2221aFactory} instance.
     * @return a new {@link Mcp2221aFactory} instance
     */
    static Mcp2221aFactory create() {
        return new DefaultMcp2221aFactory();
    }

    /**
     * Creates a new {@link Mcp2221aFactory} instance using the given {@link HidDeviceFactory} delegate.
     * @param delegate the {@link HidDeviceFactory} to use
     * @return a new {@link Mcp2221aFactory} instance
     */
    static Mcp2221aFactory create(HidDeviceFactory delegate) {
        return new DefaultMcp2221aFactory(delegate);
    }
}
