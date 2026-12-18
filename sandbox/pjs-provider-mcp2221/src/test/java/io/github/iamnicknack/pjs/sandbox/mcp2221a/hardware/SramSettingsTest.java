package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Disabled
class SramSettingsTest {

    @Test
    void test() throws Exception {
        var factory = new DefaultMcp2221aFactory();
        try (var device = factory.open(Mcp2221a.VID, Mcp2221a.PID)) {
            var settings = device.getSramSettings();
            assertNotNull(settings);
            System.out.println(settings);
        }
    }
}