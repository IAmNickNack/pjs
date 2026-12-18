package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * A fake implementation of the {@link HidDeviceFactory} interface for testing purposes.
 * This can be extended to provide more complex behaviour as needed for testing.
 */
public class FakeHidDeviceFactory implements HidDeviceFactory {

    public static FakeHidDeviceFactory of(BiFunction<Integer, Integer, HidDevice> deviceFactory) {
        return new FakeHidDeviceFactory() {
            @Override
            public HidDevice open(int vendorId, int productId) {
                return deviceFactory.apply(vendorId, productId);
            }
        };
    }

    public static FakeHidDeviceFactory of(Supplier<Iterable<HidDeviceInfo>> deviceIterableSupplier) {
        return new FakeHidDeviceFactory() {
            @Override
            public Iterable<HidDeviceInfo> enumerateDevices() {
                return deviceIterableSupplier.get();
            }
        };
    }

    @Override
    public HidDevice open(int vendorId, int productId) {
        return new FakeHidDevice();
    }

    @Override
    public Iterable<HidDeviceInfo> enumerateDevices() {
        return List.of(new HidDeviceInfo((short)0, (short)0, "000000", "iamnicknack", "fake"));
    }
}
