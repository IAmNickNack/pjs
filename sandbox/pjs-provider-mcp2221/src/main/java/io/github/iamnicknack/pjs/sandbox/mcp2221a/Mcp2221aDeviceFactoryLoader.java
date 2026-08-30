package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.model.device.DeviceFactoryLoader;
import io.github.iamnicknack.pjs.model.device.GenericDeviceFactory;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221aFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

public class Mcp2221aDeviceFactoryLoader implements DeviceFactoryLoader<Mcp2221aDeviceFactoryLoader.Mcp2221aConfig> {

    private static final int DEFAULT_VENDOR_ID = 0x04D8;
    private static final int DEFAULT_PRODUCT_ID = 0x00DD;

    private final Logger logger = LoggerFactory.getLogger(Mcp2221aDeviceFactoryLoader.class);
    private final Mcp2221aFactory factory;

    public Mcp2221aDeviceFactoryLoader() {
        this(Mcp2221aFactory.create());
    }

    public Mcp2221aDeviceFactoryLoader(Mcp2221aFactory factory) {
        this.factory = factory;
    }

    @Override
    public boolean isLoadable(Map<String, Object> properties) {
        return "mcp2221a".equals(properties.get("pjs.mode"));
    }

    @Override
    public GenericDeviceFactory load(Mcp2221aConfig config) {
        var device = factory.open(config.vendorId, config.productId);
        return new Mcp2221aDeviceFactory(device);
    }

    @Override
    public GenericDeviceFactory load(Map<String, Object> properties) {
        return load(
                new Mcp2221aConfig(
                        Optional.ofNullable((Integer) properties.get("pjs.mcp2221a.vendorId")).orElse(DEFAULT_VENDOR_ID),
                        Optional.ofNullable((Integer) properties.get("pjs.mcp2221a.productId")).orElse(DEFAULT_PRODUCT_ID)
                )
        );
    }

    public record Mcp2221aConfig(
            int vendorId,
            int productId
    ) {
        Mcp2221aConfig() {
            this(DEFAULT_VENDOR_ID, DEFAULT_PRODUCT_ID);
        }
    }
}
