package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

/**
 * MCP2221A chip settings.
 */
public record ChipSettings(
    boolean cdcSerialEnumEnable,
    ChipSecurity chipSecurity,
    int clockDivider,
    ReferenceVoltage dacReferenceVoltage,
    int dacReferenceOption,
    int dacPowerOnValue,
    boolean interruptDetectionFalling,
    boolean interruptDetectionRising,
    ReferenceVoltage adcReferenceVoltage,
    boolean dacReferenceIsVdd,
    int usbVid,
    int usbPid,
    int usbPowerAttr,
    int usbRequestedMa
) {

    /**
     * Constructs ChipSettings from a HID command payload.
     *
     * @param payload the HID command payload containing chip settings
     * @param startOffset the offset into the payload where the chip settings start
     */
    public static ChipSettings fromPayload(HidDevice.CommandPayload payload, int startOffset) {
        return new ChipSettings(
                Setting.CDC_SERIAL_ENUM_ENABLE.isSet(payload.buffer, startOffset),
                ChipSecurity.value(Setting.CHIP_SECURITY.getValue(payload.buffer, startOffset)),
                Setting.CLOCK_OUTPUT_DIVIDER.getValue(payload.buffer, startOffset),
                ReferenceVoltage.value(Setting.DAC_REFERENCE_VOLTAGE.getValue(payload.buffer, startOffset)),
                Setting.DAC_REFERENCE_OPTION.getValue(payload.buffer, startOffset),
                Setting.DAC_POWER_ON_VALUE.getValue(payload.buffer, startOffset),
                Setting.INTERRUPT_DETECTION_FALLING.isSet(payload.buffer, startOffset),
                Setting.INTERRUPT_DETECTION_RISING.isSet(payload.buffer, startOffset),
                ReferenceVoltage.value(Setting.ADC_REFERENCE_VOLTAGE.getValue(payload.buffer, startOffset)),
                Setting.DAC_REFERENCE_IS_VDD.isSet(payload.buffer, startOffset),
                (Setting.USB_VID_LOW.getValue(payload.buffer, startOffset) & 0xFF) | ((Setting.USB_VID_HIGH.getValue(payload.buffer, startOffset) & 0xFF) << 8),
                (Setting.USB_PID_LOW.getValue(payload.buffer, startOffset) & 0xFF) | ((Setting.USB_PID_HIGH.getValue(payload.buffer, startOffset) & 0xFF) << 8),
                Setting.USB_POWER_ATTR.getValue(payload.buffer, startOffset),
                Setting.USB_REQUESTED_MA.getValue(payload.buffer, startOffset)
        );
    }

    /**
     * Settings that can be configured on the MCP2221A chip.
     */
    enum Setting {
        // Chip
        // SR: 0, bit: 7
        CDC_SERIAL_ENUM_ENABLE(0, 0b1000_0000),
        // SR: 0, bit: 0, 1
        CHIP_SECURITY(0, 0b0000_0011),
        // SR: 1, bit: 0, 1, 2, 3
        CLOCK_OUTPUT_DIVIDER(1, 0b0000_1111),
        // SR: 2, bit: 6, 7
        DAC_REFERENCE_VOLTAGE(2, 0b1100_0000),
        // SR: 2, bit: 5
        DAC_REFERENCE_OPTION(2, 0b0001_0000),
        // SR: 2, bit: 0, 1, 2, 3, 4
        DAC_POWER_ON_VALUE(2, 0b0000_1111),
        // SR: 3, bit: 6
        INTERRUPT_DETECTION_FALLING(3, 0b0100_0000),
        // SR: 3, bit: 5
        INTERRUPT_DETECTION_RISING(3, 0b0010_0000),
        // SR: 3, bit: 3, 4
        ADC_REFERENCE_VOLTAGE(3, 0b0001_1000),
        // SR: 3, bit: 2
        DAC_REFERENCE_IS_VDD(3, 0b0000_0100),

        USB_VID_LOW(4, 0xFF),
        USB_VID_HIGH(5, 0xFF),
        USB_PID_LOW(6, 0xFF),
        USB_PID_HIGH(7, 0xFF),
        USB_POWER_ATTR(8, 0xFF),
        USB_REQUESTED_MA(9, 0xFF),
        // GPIO
        GPIO0(18, 0xFF),
        GPIO1(19, 0xFF),
        GPIO2(20, 0xFF),
        GPIO3(21, 0xFF),
        ;

        /**
         * The byte offset of the setting
         */
        final int offset;
        /**
         * The bit mask of the setting
         */
        final int mask;

        Setting(int offset, int mask) {
            this.offset = offset;
            this.mask = mask;
        }

        public boolean isSet(byte[] payload, int startOffset) {
            return (payload[offset + startOffset] & mask) == mask;
        }

        /**
         * Gets the value of the setting from the payload.
         */
        public int getValue(byte[] payload, int startOffset) {
            return (payload[offset + startOffset] & mask) >> Integer.numberOfTrailingZeros(mask);
        }
    }

    /**
     * The security state of the MCP2221A chip.
     */
    enum ChipSecurity {
        /**
         * The chip settings are locked and cannot be changed.
         */
        LOCKED,
        /**
         * The chip settings are protected by a password.
         */
        PASSWORD,
        /**
         * The chip settings are unlocked and can be changed.
         */
        UNLOCKED;

        static ChipSecurity value(int code) {
            return switch (code) {
                case 0 -> UNLOCKED;
                case 1 -> PASSWORD;
                default -> LOCKED;
            };
        }
    }

    /**
     * Configurable reference voltages
     */
    enum ReferenceVoltage {
        OFF,
        V1_024,
        V2_048,
        V4_096;

        static ReferenceVoltage value(int code) {
            return switch (code) {
                case 0 -> OFF;
                case 1 -> V1_024;
                case 2 -> V2_048;
                default -> V4_096;
            };
        }
    }

}
