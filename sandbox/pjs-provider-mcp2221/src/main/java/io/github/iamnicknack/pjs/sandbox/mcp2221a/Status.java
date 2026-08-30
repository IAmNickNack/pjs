package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

public record Status(
        I2CCancel i2cCancelStatus,  // 2
        I2CSpeed i2cSpeedStatus,    // 3
        int speed,                  // 4
        boolean i2cIdle,            // 8
        int i2cRequestedLength,     // 9(l) 10(h)
        int i2cCurrentLength,       // 11(l) 12(h)
        int i2cCounter,             // 13,
        int i2cSpeedDivider,        // 14,
        int i2cCurrentTimeout,      // 15
        int i2cAddress,             // 16(l) 17(h)
        boolean i2cAck,             // 20 (bit 6),
        boolean i2cScl,             // 22
        boolean i2cSda,             // 23
        boolean interrupt,          // 24,
        boolean i2cReadPending,     // 25
        int adc0,                   // 50(l) 51(h)
        int adc1,                   // 52(l) 53(h)
        int adc2                    // 54(l) 55(h)
) {
    public Status(HidDevice.CommandPayload payload) {
        this(
                I2CCancel.value(payload.buffer[2]),
                I2CSpeed.value(payload.buffer[3]),
                payload.buffer[4],
                payload.buffer[8] == 0,
                (payload.buffer[9] | (payload.buffer[10] << 8)) & 0xFFFF,
                (payload.buffer[11] | (payload.buffer[12] << 8)) & 0xFFFF,
                payload.buffer[13],
                payload.buffer[14],
                payload.buffer[15],
                (payload.buffer[16] | (payload.buffer[17] << 8)) & 0xFFFF,
                payload.buffer[20] != 0,
                payload.buffer[22] != 0,
                payload.buffer[23] != 0,
                payload.buffer[24] != 0,
                payload.buffer[25] != 0,
                (payload.buffer[50] | (payload.buffer[51] << 8)) & 0xFFFF,
                (payload.buffer[52] | (payload.buffer[53] << 8)) & 0xFFFF,
                (payload.buffer[54] | (payload.buffer[55] << 8)) & 0xFFFF
        );
    }

    public enum I2CCancel {
        NONE(0),
        MARKED(0x10),
        IDLE(0x11);

        final int value;

        I2CCancel(int value) {
            this.value = value;
        }

        static I2CCancel value(int value) {
            return switch (value) {
                case 0 -> NONE;
                case 0x10 -> MARKED;
                case 0x11 -> IDLE;
                default -> throw new IllegalArgumentException("Invalid value: " + value);
            };
        }
    }

    public enum I2CSpeed {
        NONE(0),
        CONSIDERED(0x20),
        NOT_SET(0x21);

        final int value;

        I2CSpeed(int value) {
            this.value = value;
        }

        static I2CSpeed value(int value) {
            return switch (value) {
                case 0 -> NONE;
                case 0x20 -> CONSIDERED;
                case 0x21 -> NOT_SET;
                default -> throw new IllegalArgumentException("Invalid value: " + value);
            };
        }
    }
}
