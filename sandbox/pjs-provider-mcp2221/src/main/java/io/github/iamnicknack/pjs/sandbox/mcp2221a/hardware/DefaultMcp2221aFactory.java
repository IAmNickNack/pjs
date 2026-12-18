package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.DefaultHidDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDeviceFactory;

class DefaultMcp2221aFactory implements Mcp2221aFactory {

    private final HidDeviceFactory delegate;

    DefaultMcp2221aFactory() {
        this(new DefaultHidDeviceFactory());
    }

    DefaultMcp2221aFactory(HidDeviceFactory delegate) {
        this.delegate = delegate;
    }

    @Override
    public Mcp2221a open(int vendorId, int productId) {
        HidDevice hidDevice = delegate.open(vendorId, productId);
        return new DefaultMcp2221a(hidDevice);
    }
}
