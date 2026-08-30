package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import io.github.iamnicknack.pjs.sandbox.mcp2221a.hid.HidDevice;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

/**
 * A record representing a single HID capture, consisting of a request and an optional response.
 * @param request the HID request payload
 * @param response the HID response payload, or zeroed bytes if no response was captured
 */
public record HidCapture(
        HidDevice.CommandPayload request,
        HidDevice.CommandPayload response
) {

    /**
     * Constructs a HidCapture with the given request. The response is initialised to zeroed bytes.
     * @param request the HID request payload
     */
    public HidCapture(HidDevice.CommandPayload request) {
        this(request, HidDevice.CommandPayload.of(new byte[64]));
    }

    /**
     * An iterator that reads HidCapture records from an InputStream.
     * Each capture consists of a 64-byte request followed by a 64-byte response.
     */
    static final class HidCaptureFileIterator implements Iterator<HidCapture> {

        private final InputStream inputStream;

        HidCaptureFileIterator(InputStream inputStream) {
            this.inputStream = new BufferedInputStream(inputStream, 128);
        }

        @Override
        public boolean hasNext() {
            try {
                return inputStream.available() >= 128;
            } catch (IOException e) {
                throw new CaptureReadException(e);
            }
        }

        @Override
        public HidCapture next() {
            try {
                var request = HidDevice.CommandPayload.of(inputStream.readNBytes(64));
                var response = HidDevice.CommandPayload.of(inputStream.readNBytes(64));
                return new HidCapture(request, response);
            } catch (IOException e) {
                throw new CaptureReadException(e);
            }
        }
    }

    public static class CaptureReadException extends RuntimeException {
        public CaptureReadException(Exception e) {
            super("Capture data appears invalid", e);
        }
    }

    public static class NoMoreCapturesException extends RuntimeException {
        public NoMoreCapturesException() {
            super("No more captures available");
        }
    }
}
