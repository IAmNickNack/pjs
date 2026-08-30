package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.CaptureOptions;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.capture.Mcp2221ReplayExtension;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(Mcp2221ReplayExtension.class)
//@ExtendWith(Mcp2221CaptureExtension.class)
@CaptureOptions(loggingEnabled = true, overwriteExisting = false)
class DefaultMcp2221aTest {

    @Test
    @Disabled
    void canResetDevice(Mcp2221a mcp) {
        mcp.reset();
    }

    @Test
    void canReadStatus(Mcp2221a mcp) {
        System.out.println(mcp.status());
    }

    @Test
    void canReadSramSettings(Mcp2221a mcp) {
        var sram = mcp.getSramSettings();
        System.out.println(sram);
    }

    @Test
    void canReadFlashSettings(Mcp2221a mcp) {
        var flash = mcp.flashOperations();
        System.out.println(flash.getManufacturer());
        System.out.println(flash.getProduct());
        System.out.println(flash.getSerialNumber());
    }
}
