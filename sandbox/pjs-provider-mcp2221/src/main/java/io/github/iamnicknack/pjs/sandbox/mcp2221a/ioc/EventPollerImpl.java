package io.github.iamnicknack.pjs.sandbox.mcp2221a.ioc;

import io.github.iamnicknack.pjs.device.gpio.GpioPort;
import io.github.iamnicknack.pjs.model.event.GpioChangeEvent;
import io.github.iamnicknack.pjs.model.event.GpioChangeEventType;
import io.github.iamnicknack.pjs.model.event.GpioEventListener;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultSramOperations;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class EventPollerImpl implements EventPoller, AutoCloseable {

    private final Logger logger = LoggerFactory.getLogger(EventPollerImpl.class);

    /**
     * The device whose `status` is polled for GPIO events.
     */
    private final Mcp2221a device;
    /**
     * The GPIO port which the API sees as emitting the events.
     */
    private final GpioPort gpioPort;
    /**
     * The listener to notify on GPIO events.
     */
    private final GpioEventListener<GpioPort> gpioEventListener;
    /**
     * The scheduled executor service used to schedule the polling task.
     */
    private final ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor(r -> {
        var thread = new Thread(r, "event-poller");
        thread.setDaemon(true);
        return thread;
    });
    /**
     * The SRAM operations helper used to clear interrupts.
     */
    private final Mcp2221a.SramOperations sramOperations;
    /**
     * The scheduled future representing the polling task.
     */
    private @Nullable ScheduledFuture<?> scheduledFuture;

    /**
     * Creates a new EventPollerImpl.
     * @param device the MCP2221A device
     * @param gpioPort the GPIO port which emits the events
     * @param gpioEventListener the listener to notify on GPIO events
     */
    public EventPollerImpl(Mcp2221a device, GpioPort gpioPort, GpioEventListener<GpioPort> gpioEventListener) {
        this.device = device;
        this.gpioPort = gpioPort;
        this.gpioEventListener = gpioEventListener;
        this.sramOperations = new DefaultSramOperations(device);
    }

    @Override
    public void start() {
        if (!isRunning()) {
            logger.debug("Starting event poller");
            scheduledFuture = executorService.scheduleAtFixedRate(this, 0, 5, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void stop() {
        if (isRunning()) {
            logger.debug("Stopping event poller");
            Objects.requireNonNull(scheduledFuture).cancel(false);
        }
    }

    @Override
    public boolean isRunning() {
        return this.scheduledFuture != null && !this.scheduledFuture.isCancelled();
    }

    @Override
    public void run() {
//        logger.debug("Polling for events");

        // check if interrupt is set
        if (checkAndClear()) {
            // raise event if bit set
            gpioEventListener.onEvent(new GpioChangeEvent<>(gpioPort, GpioChangeEventType.ANY));
        }
    }

    private boolean checkAndClear() {
        try {
            if (device.status().interrupt()) {
                sramOperations.clearInterrupt();
                return true;
            }
        } catch (Exception e) {
            logger.error("Error polling for events", e);
        }
        return false;
    }

    @Override
    public void close() {
        stop();
        executorService.shutdown();
    }
}
