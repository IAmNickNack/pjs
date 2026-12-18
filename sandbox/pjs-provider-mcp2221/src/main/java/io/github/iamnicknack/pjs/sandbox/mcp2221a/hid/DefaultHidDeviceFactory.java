package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import org.hid4java.jna.HidApi;
import org.hid4java.jna.HidDeviceInfoStructure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Default implementation of the {@link HidDeviceFactory} interface.
 */
public class DefaultHidDeviceFactory implements HidDeviceFactory {

    private static final Logger logger = LoggerFactory.getLogger(DefaultHidDeviceFactory.class);

    /*
     Initialise `HidApi` and register a shutdown hook to close it
     */
    static {
        HidApi.init();
        logger.info("Loaded hidapi version {}", HidApi.getVersion());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Closing hidapi");
            HidApi.exit();
        }));
    }

    @Override
    public HidDevice open(int vendorId, int productId) {
        return new DefaultHidDevice(HidApi.open(vendorId, productId, null));
//        return new LoggingHidDevice(
//                new DefaultHidDevice(HidApi.open(vendorId, productId, null))
//        );
    }

    @Override
    public Iterable<HidDeviceInfo> enumerateDevices() {
        var result = new HashSet<HidDeviceInfo>();

        new HidDeviceInfoIterator().forEachRemaining(result::add);

        return result;
    }

    private static class HidDeviceInfoIterator implements Iterator<HidDeviceInfo> {
        private final HidDeviceInfoStructure root;
        private HidDeviceInfoStructure current;

        public HidDeviceInfoIterator() {
            this.root = HidApi.enumerateDevices(0, 0);
            this.current = root;
        }

        @Override
        public boolean hasNext() {
            if (!current.hasNext()) {
                HidApi.freeEnumeration(root);
                return false;
            }
            return true;
        }

        @Override
        public HidDeviceInfo next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            var result = current;
            current = current.next;
            return new HidDeviceInfo(result);
        }
    }
}
