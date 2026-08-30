package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

/**
 * GPIO settings for the MCP2221A.
 */
public record GpioSettings(
        Gpio gpio0,
        Gpio gpio1,
        Gpio gpio2,
        Gpio gpio3
) {

    /**
     * Constructs a new GpioSettings object from the given HID command payload.
     * @param data the HID command payload
     * @param startOffset the offset in the payload where the GPIO settings start
     */
    public static GpioSettings fromPayload(HidDevice.CommandPayload data, int startOffset) {
        return new GpioSettings(
                new Gpio(data.buffer[startOffset]),
                new Gpio(data.buffer[startOffset + 1]),
                new Gpio(data.buffer[startOffset + 2]),
                new Gpio(data.buffer[startOffset + 3])
        );
    }

    public byte[] toByteArray() {
        return new byte[] {
                (byte) gpio0.intValue(),
                (byte) gpio1.intValue(),
                (byte) gpio2.intValue(),
                (byte) gpio3.intValue()
        };
    }

    public Gpio get(int index) {
        return switch (index) {
            case 0 -> gpio0;
            case 1 -> gpio1;
            case 2 -> gpio2;
            case 3 -> gpio3;
            default -> throw new IllegalArgumentException("Invalid index: " + index);
        };
    }

    /**
     * Settings that can be configured for a GPIO pin.
     */
    public enum Setting {
        OUTPUT_VALUE(0b0001_0000),
        DIRECTION(0b0000_1000),
        MODE(0b0000_0111);

        public final int mask;

        Setting(int mask) {
            this.mask = mask;
        }

        /**
         * Returns true if the setting is set in the given data.
         * @param data the data byte
         * @return true if the setting is set
         */
        boolean isSet(int data) {
            return (data & mask) == mask;
        }

        /**
         * Returns the value of the setting in the given data.
         * @param data the data byte
         * @return the value of the setting
         */
        int value(int data) {
            return (data & mask) >> Integer.numberOfTrailingZeros(mask);
        }
    }

    /**
     * The direction of a GPIO pin.
     */
    public enum Direction {
        INPUT(1),
        OUTPUT(0);

        public final int code;

        Direction(int code) {
            this.code = code;
        }

        public static Direction value(int code) {
            return switch (code) {
                case 0 -> OUTPUT;
                case 1 -> INPUT;
                default -> throw new IllegalArgumentException("Invalid code: " + code);
            };
        }
    }

    /**
     * A GPIO pin.
     */
    public record Gpio(
            boolean outputValue,
            Direction direction,
            int mode
    ) {

        Gpio(int data) {
            this(
                    Setting.OUTPUT_VALUE.isSet(data),
                    Direction.value(Setting.DIRECTION.value(data)),
                    Setting.MODE.value(data)
            );
        }

        public int intValue() {
            int value = 0;
            if (outputValue) {
                value |= Setting.OUTPUT_VALUE.mask;
            }
            value |= (direction.code << Integer.numberOfTrailingZeros(Setting.DIRECTION.mask)) & Setting.DIRECTION.mask;
            value |= (mode << Integer.numberOfTrailingZeros(Setting.MODE.mask)) & Setting.MODE.mask;
            return value;
        }

        public Gpio withOutputValue(boolean outputValue) {
            return new Gpio(outputValue, direction, mode);
        }

        public Gpio withDirection(Direction direction) {
            return new Gpio(outputValue, direction, mode);
        }

        public Gpio withMode(int mode) {
            return new Gpio(outputValue, direction, mode);
        }
    }
}
