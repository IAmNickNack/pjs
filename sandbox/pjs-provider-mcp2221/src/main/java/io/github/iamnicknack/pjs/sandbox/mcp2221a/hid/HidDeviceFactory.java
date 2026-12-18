package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

/**
 * Factory for creating HidDevice instances.
 */
public interface HidDeviceFactory {

    /**
     * Creates a new HidDevice instance for the first matching device with the given vendor and product IDs.
     * @param vendorId the vendor ID of the HID device
     * @param productId the product ID of the HID device
     * @return a new HidDevice instance
     */
    HidDevice open(int vendorId, int productId);

    /**
     * Enumerates all available HID devices.
     * @return an iterable of HidDeviceInfo objects representing the available devices
     */
    Iterable<HidDeviceInfo> enumerateDevices();

}
