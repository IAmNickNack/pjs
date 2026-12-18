package io.github.iamnicknack.pjs.sandbox.mcp2221a.ioc;

public interface EventPoller extends Runnable {
    /**
     * Start polling GPIO events.
     */
    void start();

    /**
     * Stop polling GPIO events.
     */
    void stop();

    /**
     * Check if the event poller is currently running.
     * @return true if running, false otherwise
     */
    boolean isRunning();

    EventPoller NOOP = new Noop();

    class Noop implements EventPoller {
        @Override
        public void start() {}

        @Override
        public void stop() {}

        @Override
        public boolean isRunning() { return false; }

        @Override
        public void run() {}
    }
}
