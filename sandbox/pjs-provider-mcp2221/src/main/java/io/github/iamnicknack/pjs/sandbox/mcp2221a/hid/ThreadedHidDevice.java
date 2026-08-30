package io.github.iamnicknack.pjs.sandbox.mcp2221a.hid;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Decorator for {@link HidDevice} that performs read and write operations on separate threads.
 * <p>
 * <a href="https://github.com/libusb/hidapi/wiki/Multi%E2%80%90threading-Notes">hidapi notes on multithreading</a>
 */
public class ThreadedHidDevice implements HidDevice {

    private final ExecutorService readExecutorService = Executors.newSingleThreadExecutor(r ->
            new Thread(r, "hid-read-thread")
    );

    private final HidDevice delegate;

    public ThreadedHidDevice(HidDevice delegate) {
        this.delegate = delegate;
    }

    @Override
    public synchronized CommandPayload read() {
        var future = CompletableFuture.supplyAsync(delegate::read, readExecutorService);
        return future.join();
    }

    @Override
    public synchronized int write(CommandPayload buffer) {
        return delegate.write(buffer);
    }

    @Override
    public synchronized CommandPayload writeThenRead(CommandPayload buffer) {
        var writeResult = delegate.write(buffer);
        if (writeResult < 0) {
            throw new RuntimeException("Failed to write to HID device");
        }

        var readResult = CompletableFuture.supplyAsync(delegate::read, readExecutorService).join();
        if (readResult.buffer[0] != buffer.buffer[0]) {
            throw new RuntimeException("Mismatched response from HID device");
        }

        return readResult;
    }

    @Override
    public void close() throws Exception {
        delegate.close();
        readExecutorService.shutdown();
    }
}
