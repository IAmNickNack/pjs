package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.device.gpio.GpioEventMode;
import io.github.iamnicknack.pjs.device.gpio.GpioPinMask;
import io.github.iamnicknack.pjs.device.gpio.GpioPort;
import io.github.iamnicknack.pjs.device.gpio.GpioPortConfig;
import io.github.iamnicknack.pjs.device.gpio.GpioPortFactory;
import io.github.iamnicknack.pjs.device.gpio.GpioPortMode;
import io.github.iamnicknack.pjs.model.device.DeviceConfig;
import io.github.iamnicknack.pjs.model.event.GpioEventEmitterDelegate;
import io.github.iamnicknack.pjs.model.event.GpioEventListener;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.ioc.EventPollerImpl;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Mcp2221aPortFactory implements GpioPortFactory {

    private final Logger logger = LoggerFactory.getLogger(Mcp2221aPortFactory.class);
    private final Mcp2221a delegate;
    private final Mcp2221a.GpioOperations operations;

    public Mcp2221aPortFactory(Mcp2221a delegate) {
        this.delegate = delegate;
        this.operations = delegate.gpioOperations();
    }

    @Override
    public GpioPort create(GpioPortConfig config) {
        GpioPort port;
        if ((config.mask() & 0b10) != 0 && config.eventMode() != GpioEventMode.NONE) {
            logger.warn("Unreliable IOC implementation is being requested");
            port = new PortWithEvents(config);
        } else {
            port = new PortNoEvents(config);
        }

        port.setDirection(config.portMode());
        if (config.portMode() == GpioPortMode.OUTPUT) {
            port.write(config.defaultValue());
        }

        return port;
    }

    /**
     * Port which supports only read and write. No IOC
     */
    private class PortNoEvents implements GpioPort {
        private final GpioPortConfig config;
        private final GpioPinMask maskOperations;
        private final int mask;

        public PortNoEvents(GpioPortConfig config) {
            this.config = config;
            maskOperations = GpioPinMask.fromMask(config.mask());
            mask = (int)config.mask();
        }

        @Override
        public DeviceConfig<GpioPort> getConfig() {
            return config;
        }

        @Override
        public void addListener(GpioEventListener<GpioPort> listener) {
            throw new UnsupportedOperationException("No events supported");
        }

        @Override
        public void removeListener(GpioEventListener<GpioPort> listener) {
            throw new UnsupportedOperationException("No events supported");
        }

        @Override
        public Integer read() {
            int inValue = operations.getGpioMask(mask);
            return (int)maskOperations.unmaskValue(inValue);
        }

        @Override
        public void write(Integer value) {
            int outValue = (int)maskOperations.maskValue(value);
            operations.setGpioMask(outValue, mask);
        }

        @Override
        public void setDirection(GpioPortMode direction) {
            if (direction == GpioPortMode.OUTPUT) {
                operations.setDirectionMask(0, mask);
            } else {
                operations.setDirectionMask(0x0F, mask);
            }
        }

        @Override
        public void close() throws Exception {
            setDirection(GpioPortMode.INPUT);
        }
    }

    /**
     * Port which might support IOC. The current recommendation is to not use it.
     */
    private class PortWithEvents extends PortNoEvents {
        private final GpioEventEmitterDelegate<GpioPort> eventEmitterDelegate = new GpioEventEmitterDelegate<>();
        private final EventPollerImpl eventPoller;

        public PortWithEvents(GpioPortConfig config) {
            super(config);

            Mcp2221a.SramOperations sramOperations = delegate.sramOperations();
            sramOperations.setInterruptDetection(switch (config.eventMode()) {
                case GpioEventMode.BOTH -> Mcp2221a.SramOperations.EdgeDetection.BOTH;
                case GpioEventMode.RISING -> Mcp2221a.SramOperations.EdgeDetection.RISING;
                case GpioEventMode.FALLING -> Mcp2221a.SramOperations.EdgeDetection.FALLING;
                case GpioEventMode.NONE -> Mcp2221a.SramOperations.EdgeDetection.NONE;
            });

            var sramSettings = sramOperations.readSettings();
            var gpioSettings = sramSettings.gpioSettings();
            var gpio1 = gpioSettings.gpio1();
            if (gpio1.mode() != 4) {
                throw new IllegalStateException("GPIO1 must be in mode 4");
            }

            sramOperations.clearInterrupt();
            eventPoller = new EventPollerImpl(delegate, this, eventEmitterDelegate);
        }

        @Override
        public void addListener(GpioEventListener<GpioPort> listener) {
            eventEmitterDelegate.addListener(listener);
            if (!eventPoller.isRunning()) {
                eventPoller.start();
            }
        }

        @Override
        public void removeListener(GpioEventListener<GpioPort> listener) {
            eventEmitterDelegate.removeListener(listener);
            if (eventEmitterDelegate.getListenerCount() == 0) {
                eventPoller.stop();
            }
        }

        @Override
        public void close() throws Exception {
            super.close();
            eventPoller.close();
        }
    }
}
