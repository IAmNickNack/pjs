package io.github.iamnicknack.pjs.sandbox.mcp2221a;

import io.github.iamnicknack.pjs.device.i2c.I2C;
import io.github.iamnicknack.pjs.device.i2c.I2CConfig;
import io.github.iamnicknack.pjs.device.i2c.I2CFactory;
import io.github.iamnicknack.pjs.model.device.DeviceConfig;
import io.github.iamnicknack.pjs.sandbox.mcp2221a.hardware.Mcp2221a;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Mcp2221aI2CFactory implements I2CFactory {

    private final Logger logger = LoggerFactory.getLogger(Mcp2221aI2CFactory.class);
    private final Mcp2221a.I2COperations operations;

    public Mcp2221aI2CFactory(Mcp2221a delegate) {
        this.operations = delegate.i2cOperations();
    }

    @Override
    public I2C create(I2CConfig config) {

        if (!operations.isIdle()) {
            operations.release();
        }

        return new I2C() {
            @Override
            public void close() {
                if (!operations.isIdle()) {
                    operations.release();
                }
            }

            @Override
            public void transfer(Message... messages) {
                for (var i = 0; i < messages.length; i++) {
                    var address = messages[i].address();
                    if (messages[i].type() == Message.Type.WRITE) {
                        if (messages.length == 1) {
                            operations.writeData(address, messages[i].data(), messages[i].offset(), messages[i].length());
                        } else if (i == 0) {
                            operations.writeDataNoStop(address, messages[i].data(), messages[i].offset(), messages[i].length());
                        } else {
                            operations.writeDataRepeatedStart(address, messages[i].data(), messages[i].offset(), messages[i].length());
                        }
                    } else {
                        if (i == 0) {
                            operations.readData(address, messages[i].data(), messages[i].offset(), messages[i].length());
                        } else {
                            operations.readDataRepeatedStart(address, messages[i].data(), messages[i].offset(), messages[i].length());
                        }
                    }
                }

                operations.release();
            }

            @Override
            public DeviceConfig<I2C> getConfig() {
                return config;
            }
        };
    }
}
