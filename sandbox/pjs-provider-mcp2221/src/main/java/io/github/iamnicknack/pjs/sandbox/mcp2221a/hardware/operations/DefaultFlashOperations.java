package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.ChipSettings;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.GpioSettings;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

import java.nio.charset.StandardCharsets;

public class DefaultFlashOperations implements Mcp2221a.FlashOperations {

    private final Mcp2221a delegate;

    public DefaultFlashOperations(Mcp2221a delegate) {
        this.delegate = delegate;
    }

    @Override
    public ChipSettings getChipSettings() {
        return ChipSettings.fromPayload(readFlash(Mcp2221a.Setting.CHIP_SETTINGS), 4);
    }

    @Override
    public GpioSettings getGpioSettings() {
        return GpioSettings.fromPayload(readFlash(Mcp2221a.Setting.GPIO_SETTINGS), 4);
    }

    @Override
    public void setGpioSettings(GpioSettings settings) {
        var payload = new HidDevice.CommandPayload().insertAtOffset(settings.toByteArray(), 2);
        writeFlash(Mcp2221a.Setting.GPIO_SETTINGS, payload);
    }

    @Override
    public String getManufacturer() {
        return getString(readFlash(Mcp2221a.Setting.MANUFACTURER));
    }

    @Override
    public String getProduct() {
        return getString(readFlash(Mcp2221a.Setting.PRODUCT));
    }

    @Override
    public String getSerialNumber() {
        return getString(readFlash(Mcp2221a.Setting.SERIAL_NUMBER));
    }

    private HidDevice.CommandPayload readFlash(Mcp2221a.Setting setting) {
        var value = delegate.sendCommand(Mcp2221a.Command.READ_FLASH, data -> {
            data[1] = setting.code;
        });
        var length = (value.buffer[2] & 0xFF) + 4;
        return HidDevice.CommandPayload.of(value.buffer, 0, length);
    }

    private void writeFlash(Mcp2221a.Setting setting, HidDevice.CommandPayload payload) {
        delegate.sendCommand(Mcp2221a.Command.WRITE_FLASH, data -> {
            data[1] = setting.code;
            System.arraycopy(payload.buffer, 2, data, 2, payload.buffer.length - 2);
        });
    }

    private String getString(HidDevice.CommandPayload data) {
        if (data.buffer[1] == 0 && data.buffer[2] >= 2) {
            int length = data.buffer[2] & 0xFF;
            return new String(data.buffer, 4, length - 2, StandardCharsets.UTF_16LE);
        }
        throw new RuntimeException("Failed to get string: " + data.buffer[1]);
    }
}
