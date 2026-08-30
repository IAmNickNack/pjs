package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import org.hid4java.jna.HidDeviceInfoStructure;

/**
 * Immutable summary of a HID device as provided by {@link HidDeviceFactory#enumerateDevices()}
 * @param vendorId the vendor ID of the HID device
 * @param productId the product ID of the HID device
 * @param serialNumber the serial number of the HID device
 * @param manufacturer the manufacturer of the HID device
 * @param product the product name of the HID device
 */
public record HidDeviceInfo(
        short vendorId,
        short productId,
        String serialNumber,
        String manufacturer,
        String product
) {
    /**
     * Constructs a new {@link HidDeviceInfo} from the given {@link HidDeviceInfoStructure}.
     * @param structure the HID device info structure
     */
    HidDeviceInfo(HidDeviceInfoStructure structure) {
        this(
                structure.vendor_id,
                structure.product_id,
                structure.serial_number.toString(),
                structure.manufacturer_string.toString(),
                structure.product_string.toString());
    }
}
