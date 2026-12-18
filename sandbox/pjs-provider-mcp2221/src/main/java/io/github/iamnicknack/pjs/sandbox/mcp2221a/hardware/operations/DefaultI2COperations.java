package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

import java.util.function.Function;

import static io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a.Command.I2C_READ_GET_I2C_DATA;
import static io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a.Command.STATUS;

public class DefaultI2COperations implements Mcp2221a.I2COperations {

    private final Mcp2221a device;

    public DefaultI2COperations(Mcp2221a device) {
        this.device = device;
    }

    @Override
    public void setBaudRate(int baudRate) {
        device.sendCommand(STATUS, data -> {
            data[3] = 0x20;
            data[4] = (byte) (Math.round(12_000_000.0 / baudRate) - 2);
        });
    }

    @Override
    public boolean isIdle() {
        return device.status().i2cIdle();
    }

    @Override
    public void release() {
        device.sendCommand(STATUS, data -> data[2] = 0x10);
    }

    @Override
    public boolean writeData(int address, byte[] data, int offset, int length) {
        return performWrite(Mcp2221a.Command.I2C_WRITE, address, data, offset, length);
    }

    @Override
    public boolean writeDataRepeatedStart(int address, byte[] data, int offset, int length) {
        return performWrite(Mcp2221a.Command.I2C_WRITE_REPEATED_START, address, data, offset, length);
    }

    @Override
    public boolean writeDataNoStop(int address, byte[] data, int offset, int length) {
        return performWrite(Mcp2221a.Command.I2C_WRITE_NO_STOP, address, data, offset, length);
    }

    @Override
    public boolean readData(int address, byte[] data, int offset, int length) {
        return performRead(Mcp2221a.Command.I2C_READ, address, data, offset, length);
    }

    @Override
    public boolean readDataRepeatedStart(int address, byte[] data, int offset, int length) {
        return performRead(Mcp2221a.Command.I2C_READ_REPEATED_START, address, data, offset, length);
    }

    protected boolean performWrite(Mcp2221a.Command command, int address, byte[] buffer, int offset, int length) {
        var response = executeSynchronized(device ->
                device.sendCommand(command, data -> {
                    data[1] = (byte) (length & 0xFF);
                    data[2] = (byte) ((length >> 8) & 0xFF);
                    data[3] = (byte) (address << 1 & 0xFF);

                    System.arraycopy(buffer, offset, data, 4, Math.min(length, data.length - 4));
                })
        );

        if (response.buffer[1] != 0) {
            throw new Mcp2221a.I2COperations.I2CException("Write command failed", device.status());
        }

        return true;
    }

    protected boolean performRead(Mcp2221a.Command command, int address, byte[] buffer, int offset, int length) {
        var response = executeSynchronized(device -> {
            device.sendCommand(command, data -> {
                data[1] = (byte) (length & 0xFF);
                data[2] = (byte) ((length >> 8) & 0xFF);
                data[3] = (byte) ((address << 1) & 0xFF);
            });

            return device.sendCommand(I2C_READ_GET_I2C_DATA);
        });

        // check command status
        if ((response.buffer[1] & 0xFF) != 0) {
            throw new Mcp2221a.I2COperations.I2CException("Read command failed", device.status());
        }
        var packetLength = response.buffer[3] & 0xFF;
        // check for payload status
        if (packetLength == 127) {
            throw new Mcp2221a.I2COperations.I2CException("Data read failed", device.status());
        }
        // copy data buffer
        System.arraycopy(response.buffer, 4, buffer, offset, Math.min(length, packetLength));
        return true;
    }

    private HidDevice.CommandPayload executeSynchronized(Function<Mcp2221a, HidDevice.CommandPayload> supplier) {
        synchronized (device) {
            return supplier.apply(device);
        }
    }

    public void unlockAfterLongPayloadFreeze() {
        try {
            device.sendCommand(Mcp2221a.Command.I2C_WRITE, data -> {
                data[1] = 1;
                data[2] = 0;
                data[3] = 0;
            });
        } finally {
            device.reset();
        }
    }
}
