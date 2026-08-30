package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;

public class DefaultGpioOperations implements Mcp2221a.GpioOperations {

    private final Mcp2221a delegate;

    public DefaultGpioOperations(Mcp2221a delegate) {
        this.delegate = delegate;
    }

    @Override
    public void setDirectionMask(int maskValue, int applyMask) {
        delegate.sendCommand(Mcp2221a.Command.SET_GPIO, data -> {
            for (int i = 0; i < 4; i++) {
                if ((applyMask & (1 << i)) == 0) {
                    continue;
                }

                var index = 2 + (i * 4);
                data[index + 2] = 1;
                data[index + 3] = (byte) ((maskValue & (1 << i)) != 0 ? 1 : 0);
            }
        });
    }

    @Override
    public int getDirectionMask(int applyMask) {
        var response = delegate.sendCommand(Mcp2221a.Command.GET_GPIO);

        var value = 0;
        for (int i = 0; i < 4; i++) {
            if ((applyMask & (1 << i)) == 0) {
                continue;
            }

            var index = 3 + (i * 2);
            var byteValue = response.buffer[index] & 0xFF;
            if (byteValue == 0xEE) {
                throw new RuntimeException("Pin " + i + " is not configured for GPIO");
            } else if (byteValue != 0) {
                value |= 1 << i;
            }
        }
        return value;
    }

    @Override
    public void setGpioMask(int maskValue, int applyMask) {
        delegate.sendCommand(Mcp2221a.Command.SET_GPIO, data -> {
            for (int i = 0; i < 4; i++) {
                if ((applyMask & (1 << i)) == 0) {
                    continue;
                }

                var index = 2 + (i * 4);
                data[index] = 1;
                data[index + 1] = (byte) ((maskValue & (1 << i)) != 0 ? 1 : 0);
            }
        });
    }

    @Override
    public void setGpioValue(int gpio, boolean value) {
        delegate.sendCommand(Mcp2221a.Command.SET_GPIO, data -> {
            var index = 2 + (gpio * 4);
            data[index] = 1;
            data[index + 1] = (byte) (value ? 1 : 0);
        });
    }

    @Override
    public int getGpioMask(int applyMask) {
        var response = delegate.sendCommand(Mcp2221a.Command.GET_GPIO);

        var value = 0;
        for (int i = 0; i < 4; i++) {
            if ((applyMask & (1 << i)) == 0) {
                continue;
            }

            var index = 2 + (i * 2);
            var byteValue = response.buffer[index] & 0xFF;
            if (byteValue == 0xEE) {
                throw new RuntimeException("Pin " + i + " is not configured for GPIO");
            } else if (byteValue != 0) {
                value |= 1 << i;
            }
        }
        return value;
    }
}