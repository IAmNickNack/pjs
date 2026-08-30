package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

/**
 * Represents a HID device.
 */
public interface HidDevice extends AutoCloseable {

    /**
     * Reads bytes of data from the HID device.
     * @return The data read from the device.
     */
    CommandPayload read();

    /**
     * Writes data to the HID device.
     * @param buffer The data to write to the device.
     * @return The number of bytes written.
     */
    int write(CommandPayload buffer);

    /**
     * Atomically writes data to the HID device and then reads data from the device.
     * @param buffer The data to write to the device.
     * @return The data read from the device.
     */
    CommandPayload writeThenRead(CommandPayload buffer);

    /**
     * Represents a command payload for the HID device. The buffer is guaranteed to be 64 bytes long.
     */
    final class CommandPayload {

        private static final int MAX_LENGTH = 64;

        public final byte[] buffer = new byte[MAX_LENGTH];

        public CommandPayload insertAtOffset(byte[] bytes, int offset) {
            if (bytes.length + offset > MAX_LENGTH) {
                throw new IllegalArgumentException("Byte array too long");
            }
            System.arraycopy(bytes, 0, buffer, offset, bytes.length);
            return this;
        }

        @Override
        public String toString() {
            return "CommandPayload { 0x" + Integer.toHexString(buffer[0] & 0xFF) + " }";
        }

        /**
         * Creates a CommandPayload from the given byte array.
         * @param bytes the byte array
         * @return the CommandPayload
         */
        public static CommandPayload of(byte[] bytes) {
            if (bytes.length > MAX_LENGTH) {
                throw new IllegalArgumentException("Byte array too long");
            }
            CommandPayload payload = new CommandPayload();
            System.arraycopy(bytes, 0, payload.buffer, 0, bytes.length);
            return payload;
        }

        /**
         * Creates a CommandPayload from the given byte array.
         * @param bytes the byte array
         * @param offset the offset into the byte array
         * @param length the length of the data to copy
         * @return the CommandPayload
         */
        public static CommandPayload of(byte[] bytes, int offset, int length) {
            if (offset + length > MAX_LENGTH) {
                throw new IllegalArgumentException("Byte array too long");
            }
            CommandPayload payload = new CommandPayload();
            System.arraycopy(bytes, offset, payload.buffer, 0, length);
            return payload;
        }

        /**
         * Creates a CommandPayload from the given byte array.
         * @param bytes the byte array
         * @param offset the offset into the byte array
         * @return the CommandPayload
         */
        public static CommandPayload of(byte[] bytes, int offset) {
            return of(bytes, offset, bytes.length - offset);
        }
    }

    /**
     * A delegate implementation of the HidDevice interface that forwards calls to another HidDevice instance.
     * This can be used to add additional behaviour or modify the behaviour of an existing HidDevice instance by
     * overriding the methods in this class as needed.
     */
    class Delegate implements HidDevice {

        private final HidDevice delegate;

        public Delegate(HidDevice delegate) {
            this.delegate = delegate;
        }

        @Override
        public CommandPayload read() {
            return delegate.read();
        }

        @Override
        public int write(CommandPayload buffer) {
            return delegate.write(buffer);
        }

        @Override
        public CommandPayload writeThenRead(CommandPayload buffer) {
            return delegate.writeThenRead(buffer);
        }

        @Override
        public void close() throws Exception {
            delegate.close();
        }
    }
}
