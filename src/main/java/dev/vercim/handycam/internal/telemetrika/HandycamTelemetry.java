package dev.vercim.handycam.internal.telemetrika;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.time.Clock;
import java.time.Duration;
import java.util.function.BooleanSupplier;

public final class HandycamTelemetry {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Duration DISABLED_RECHECK = Duration.ofMinutes(1);

    private HandycamTelemetry() {}

    public static Telemetry build(Telemetry.Builder builder, BooleanSupplier enabled) {
        HttpTransport transport = new HttpTransport();
        return builder.enabled(enabled).build(Clock.systemUTC(), new DeliveryWorker(), (endpoint, snapshot) -> {
            LOG.info("Handycam telemetry snapshot collected");
            if (!enabled.getAsBoolean()) {
                throw new TelemetryDisabledException();
            }
            Transport.Response response = transport.post(endpoint, snapshot);
            int status = response.status();
            if (status >= 200 && status < 300) {
                LOG.info("Handycam telemetry snapshot sent (HTTP {})", status);
            }
            return response;
        });
    }

    private static final class DeliveryWorker implements Worker {
        private final Worker delegate = new Worker.Scheduled();
        private boolean stopped;

        @Override
        public synchronized void schedule(Runnable task, Duration delay) {
            if (stopped) {
                return;
            }
            delegate.schedule(() -> {
                try {
                    task.run();
                } catch (TelemetryDisabledException ignored) {
                    // Resume eligibility checks without recording an HTTP attempt.
                    schedule(task, DISABLED_RECHECK);
                }
            }, delay);
        }

        @Override
        public synchronized void stop() {
            stopped = true;
            delegate.stop();
        }
    }

    private static final class TelemetryDisabledException extends RuntimeException {}
}
