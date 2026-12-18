package io.github.iamnicknack.pjs.sandbox.mcp2221a.capture;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

@FunctionalInterface
public interface HidCaptureIterable extends Iterable<HidCapture> {

    static HidCaptureIterable of(Path path) {
        try (InputStream inputStream = Files.newInputStream(path)) {
            return of(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read HID capture file: " + path, e);
        }
    }

    static HidCaptureIterable of(String resource) {
        try (InputStream inputStream = HidCaptureIterable.class.getResourceAsStream(resource)) {
            if (inputStream == null) {
                throw new RuntimeException("Unable to find HID capture resource: " + resource);
            }
            return of(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read HID capture resource: " + resource, e);
        }
    }

    static HidCaptureIterable of(InputStream inputStream) {
        var list = new ArrayList<HidCapture>();
        new HidCapture.HidCaptureFileIterator(inputStream).forEachRemaining(list::add);
        return list::iterator;
    }
}
