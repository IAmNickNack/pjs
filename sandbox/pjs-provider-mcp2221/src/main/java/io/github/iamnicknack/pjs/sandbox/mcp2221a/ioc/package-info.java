/**
 * IOC implementation for MCP2221A.
 * <p>
 * The hardware implementation of IOC on the MCP2221A does not appear to be reliable. It is thought that the interrupt
 * flag is cleared on read (as per the MCP23xxx devices). This, in combination with a multiplexed output register,
 * means that async polling of events becomes unreliable when other interactions with the device can affect
 * the output register.
 * <p>
 * Further development of IOC is not currently planned. However, a companion module may provide a workaround
 * using 74HC74 and 74HC86/04 components ICs.
 */
@NullMarked
package io.github.iamnicknack.pjs.sandbox.mcp2221a.ioc;

import org.jspecify.annotations.NullMarked;
