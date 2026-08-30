package io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultFlashOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultGpioOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultI2COperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.operations.DefaultSramOperations;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Default {@link Mcp2221a} implementation.
 * <p>
 * This implementation uses a single thread executor to ensure that all operations are executed sequentially.
 */
class DefaultMcp2221a implements Mcp2221a {

    private final HidDevice hidDevice;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor(r -> new Thread(r, "mcp2221a"));

    private final FlashOperations flashOperations;
    private final GpioOperations gpioOperations;
    private final SramOperations sramOperations;
    private final I2COperations i2cOperations;

    DefaultMcp2221a(HidDevice hidDevice) {
        this.hidDevice = hidDevice;
        this.flashOperations = new DefaultFlashOperations(this);
        this.gpioOperations = new DefaultGpioOperations(this);
        this.sramOperations = new DefaultSramOperations(this);
        this.i2cOperations = new DefaultI2COperations(this);
    }

    @Override
    public HidDevice.CommandPayload sendCommand(Command command, Consumer<byte[]> payloadModifier) {
        var payload = new HidDevice.CommandPayload();
        payload.buffer[0] = command.code;
        payloadModifier.accept(payload.buffer);
        return (command == Command.RESET) ? fireAndForget(payload) : sendAndRead(payload);
    }

    /**
     * Send a command and read the response payload
     * @param payload the command payload
     * @return the command response payload
     */
    private HidDevice.CommandPayload sendAndRead(HidDevice.CommandPayload payload) {
        var result = CompletableFuture.supplyAsync(() ->
                this.hidDevice.writeThenRead(payload), executorService
        ).join();

        if (result.buffer[1] != 0) {
            throw new RuntimeException("Failed to write payload: " + Command.valueOf(result.buffer[0]) +  ", " +  result.buffer[1]);
        }

        return result;
    }

    /**
     * Send a command and ignore the response payload
     * @param payload the command payload
     * @return the input command payload
     */
    private HidDevice.CommandPayload fireAndForget(HidDevice.CommandPayload payload) {
        return CompletableFuture.supplyAsync(() -> {
            this.hidDevice.write(payload);
            return payload;
        }, executorService).join();
    }

    @Override
    public void close() throws Exception {
        hidDevice.close();
        executorService.shutdown();
    }

    @Override
    public FlashOperations flashOperations() {
        return flashOperations;
    }

    @Override
    public GpioOperations gpioOperations() {
        return gpioOperations;
    }

    @Override
    public SramOperations sramOperations() {
        return sramOperations;
    }

    @Override
    public I2COperations i2cOperations() {
        return i2cOperations;
    }
}
