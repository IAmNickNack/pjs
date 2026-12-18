package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.Status;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultFlashOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultGpioOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultI2COperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultSramOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

import java.util.function.Consumer;

/**
 * Base operations for the MCP2221A.
 */
public interface Mcp2221a extends AutoCloseable {

    int VID = 0x04D8;
    int PID = 0x00DD;

    /**
     * Commands that can be sent to the MCP2221A.
     */
    enum Command {
        STATUS(0x10, 5, 56),

        READ_FLASH(0xB0, 2, 3),
        WRITE_FLASH(0xB1, 2, 2),
        SET_GPIO(0x50, 18, 18),
        GET_GPIO(0x51, 1, 10),

        I2C_WRITE(0x90, 4, 3),
        I2C_WRITE_REPEATED_START(0x92, 4, 3),
        I2C_WRITE_NO_STOP(0x94, 4, 3),

        I2C_READ(0x91, 4, 3),
        I2C_READ_REPEATED_START(0x93, 4, 3),
        I2C_READ_GET_I2C_DATA(0x40, 4, 3),

        SET_SRAM_SETTINGS(0x60, 12, 2),
        GET_SRAM_SETTINGS(0x61, 1, 26),

        RESET(0x70, 4, 0)
        ;
        public final byte code;
        public final int commandLength;
        public final int responseLength;

        Command(int code, int commandLength, int responseLength) {
            this.code = (byte) code;
            this.commandLength = commandLength;
            this.responseLength = responseLength;
        }

        @Override
        public String toString() {
            return super.toString() + "(0x" + Integer.toHexString(code & 0xFF) + ")";
        }

        public static Command valueOf(int code) {
            return switch (code & 0xFF) {
                case 0x10 -> STATUS;
                case 0xB0 -> READ_FLASH;
                case 0xB1 -> WRITE_FLASH;
                case 0x50 -> SET_GPIO;
                case 0x51 -> GET_GPIO;
                case 0x90 -> I2C_WRITE;
                case 0x92 -> I2C_WRITE_REPEATED_START;
                case 0x94 -> I2C_WRITE_NO_STOP;
                case 0x91 -> I2C_READ;
                case 0x93 -> I2C_READ_REPEATED_START;
                case 0x40 -> I2C_READ_GET_I2C_DATA;
                case 0x60 -> SET_SRAM_SETTINGS;
                case 0x61 -> GET_SRAM_SETTINGS;
                case 0x70 -> RESET;
                default -> throw new IllegalArgumentException("Unknown command code: " + code);
            };
        }
    }

    /**
     * Settings that can be read from or written to the MCP2221A.
     */
    enum Setting {
        CHIP_SETTINGS(0x00),
        GPIO_SETTINGS(0x01),
        MANUFACTURER(0x02),
        PRODUCT(0x03),
        SERIAL_NUMBER(0x04),
        FACTORY_SERIAL_NUMBER(0x05);

        public final byte code;

        Setting(int code) {
            this.code = (byte) code;
        }
    }

    /**
     * Utility to tidy up sending commands to the MCP2221A.
     * @param command the command code to send
     * @param payloadModifier a function to modify the command payload
     * @return the response command payload
     */
    HidDevice.CommandPayload sendCommand(Command command, Consumer<byte[]> payloadModifier);

    /**
     * Utility to tidy up sending commands to the MCP2221A.
     * @param command the command code to send
     * @return the response command payload
     */
    default HidDevice.CommandPayload sendCommand(Command command) {
        return sendCommand(command, _ -> {});
    }

    /**
     * Get the current status of the MCP2221A.
     * @return the current status
     */
    default Status status() {
        var status = sendCommand(Command.STATUS);
        return new Status(status);
    }

    /**
     * Reset the MCP2221A.
     */
    default void reset() {
        sendCommand(Command.RESET, payload -> {
            payload[1] = (byte) 0xAB;
            payload[2] = (byte) 0xCD;
            payload[3] = (byte) 0xEF;
        });
    }

    /**
     * SRAM settings.
     * @return the SRAM settings
     */
    default SramSettings getSramSettings() {
        var payload = sendCommand(Command.GET_SRAM_SETTINGS);
        return SramSettings.fromReadResponsePayload(payload);
    }

    default GpioOperations gpioOperations() {
        return new DefaultGpioOperations(this);
    }

    default I2COperations i2cOperations() {
        return new DefaultI2COperations(this);
    }

    default FlashOperations flashOperations() {
        return new DefaultFlashOperations(this);
    }

    default SramOperations sramOperations() {
        return new DefaultSramOperations(this);
    }

    /**
     * GPIO operations.
     */
    interface GpioOperations {

        /**
         * Sets the direction of the specified GPIOs
         * @param maskValue the values to set
         * @param applyMask a bitmask indicating which GPIOs to set
         */
        void setDirectionMask(int maskValue, int applyMask);

        /**
         * Sets the direction of the specified GPIOs
         * @param mask the bitmask indicating which GPIOs to set as output
         */
        default void setDirectionMask(int mask) {
            setDirectionMask(mask, 0x0F);
        }

        /**
         * Gets the direction of the specified GPIOs
         * @param applyMask a bitmask indicating which GPIOs to get
         * @return a bitmask indicating the direction of the specified GPIOs
         */
        int getDirectionMask(int applyMask);

        /**
         * Gets the direction of the specified gpio offset
         * @param gpio the gpio offset to get the direction of
         * @return 0 if the gpio is configured as input, 1 if it is configured as output
         */
        default GpioSettings.Direction getDirection(int gpio) {
            var value = (getDirectionMask(1 << gpio) >> gpio) & 1;
            return value == 0 ? GpioSettings.Direction.OUTPUT : GpioSettings.Direction.INPUT;
        }

        /**
         * Set all GPIOs specified by `applyMask` to the value provided by `maskValue`
         * @param maskValue the values to set
         * @param applyMask a bitmask indicating which GPIOs to set
         */
        void setGpioMask(int maskValue, int applyMask);

        /**
         * Set all four GPIOs to the value provided by `maskValue`
         * @param maskValue the values to set
         */
        default void setGpioMask(int maskValue) {
            setGpioMask(maskValue, 0x0F);
        }

        /**
         * Set the specified GPIO to the given value
         * @param gpio the GPIO to set
         * @param value the value to set
         */
        default void setGpioValue(int gpio, boolean value) {
            setGpioMask(((value) ? 1 : 0) << gpio, 0x0F);
        }

        /**
         * Get the GPIO mask for the specified GPIOs
         * @param applyMask a bitmask indicating which GPIOs to get
         * @return the GPIO mask
         */
        int getGpioMask(int applyMask);

        default int getGpioMask() {
            return getGpioMask(0x0F);
        }
    }

    /**
     * I2C operations.
     */
    interface I2COperations {
        /**
         * Set the baud rate for I2C operations
         * @param baudRate the baud rate to set
         */
        void setBaudRate(int baudRate);

        /**
         * Check if the I2C bus is idle
         * @return true if the I2C bus is idle, false otherwise
         */
        boolean isIdle();

        /**
         * Release the I2C bus
         */
        void release();

        /**
         * Write data to the I2C bus
         * @param address the I2C address to write to
         * @param data the data to write
         * @param offset the offset within the data array to start writing from
         * @param length the number of bytes to write
         * @return true if the write operation was successful, false otherwise
         */
        boolean writeData(int address, byte[] data, int offset, int length);

        /**
         * Write data to the I2C bus with a repeated start condition.
         * <p>
         * This is used to send messages `1..n` in a multi-message transaction / register operation.
         * @param address the I2C address to write to
         * @param data the data to write
         * @param offset the offset within the data array to start writing from
         * @param length the number of bytes to write
         * @return true if the write operation was successful, false otherwise
         */
        boolean writeDataRepeatedStart(int address, byte[] data, int offset, int length);

        /**
         * Write data to the I2C bus without sending a stop condition.
         * <p>
         * This is used to start a multi-message transaction / register operation where subsequent messages will be sent
         * using {@link #writeDataRepeatedStart(int, byte[], int, int)}
         * @param address the I2C address to write to
         * @param data the data to write
         * @param offset the offset within the data array to start writing from
         * @param length the number of bytes to write
         * @return true if the write operation was successful, false otherwise
         */
        boolean writeDataNoStop(int address, byte[] data, int offset, int length);

        /**
         * Read data from the I2C bus.
         * @param address the I2C address to read from
         * @param data the buffer to read data into
         * @param offset the offset within the data array to start reading into
         * @param length the number of bytes to read
         * @return true if the read operation was successful, false otherwise
         */
        boolean readData(int address, byte[] data, int offset, int length);

        /**
         * Read data from the I2C bus with a repeated start condition.
         * <p>
         * This is used to send messages `1..n` in a multi-message transaction / register operation.
         * @param address the I2C address to read from
         * @param data the buffer to read data into
         * @param offset the offset within the data array to start reading into
         * @param length the number of bytes to read
         * @return true if the read operation was successful, false otherwise
         */
        boolean readDataRepeatedStart(int address, byte[] data, int offset, int length);

        class I2CException extends RuntimeException {
            private final Status status;

            public I2CException(String message, Status status) {
                super(message);
                this.status = status;
            }

            public Status getStatus() {
                return status;
            }
        }
    }

    /**
     * SRAM operations.
     */
    interface SramOperations {
        enum EdgeDetection {
            NONE(0),
            RISING(1),
            FALLING(2),
            BOTH(3);

            final int value;

            EdgeDetection(int value) {
                this.value = value;
            }
        }

        /**
         * Enable interrupt detection
         * @param edgeDetection the edge detection mode to set (rising, falling, both)
         */
        void setInterruptDetection(EdgeDetection edgeDetection);

        /**
         * Clear the interrupt flag
         */
        void clearInterrupt();

        /**
         * Configure the GPIO settings
         * @param settings the GPIO settings to apply
         */
        void configureGpio(GpioSettings settings);

        /**
         * Read the current SRAM settings
         */
        SramSettings readSettings();
    }

    /**
     * Operations to read or modify settings stored in flash memory.
     */
    interface FlashOperations {
        /**
         * Get the chip settings
         * @return the chip settings
         */
        ChipSettings getChipSettings();

        /**
         * Get the GPIO settings
         * @return the GPIO settings
         */
        GpioSettings getGpioSettings();

        /**
         * Write new GPIO settings to flash memory
         * @param settings the GPIO settings to apply
         */
        void setGpioSettings(GpioSettings settings);

        /**
         * Get the manufacturer name
         * @return the manufacturer name
         */
        String getManufacturer();

        /**
         * Get the product name
         * @return the product name
         */
        String getProduct();

        /**
         * Get the serial number
         * @return the serial number
         */
        String getSerialNumber();
    }
}
