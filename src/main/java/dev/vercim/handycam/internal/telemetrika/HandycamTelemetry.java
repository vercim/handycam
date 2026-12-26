package dev.vercim.handycam.internal.telemetrika;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.function.BooleanSupplier;

public final class HandycamTelemetry {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Duration DISABLED_RECHECK = Duration.ofMinutes(1);

    private HandycamTelemetry() {}

    public static Telemetry build(Telemetry.Builder builder, BooleanSupplier enabled) {
        HttpTransport transport = new HttpTransport();
        Clock clock = Clock.systemUTC();
        DeliveryWorker worker = new DeliveryWorker(clock);
        BooleanSupplier permission = () -> worker.checkEnabled(enabled.getAsBoolean());
        return builder.enabled(permission).build(clock, worker, (endpoint, snapshot) -> {
            if (!permission.getAsBoolean()) {
                throw new TelemetryDisabledException();
            }
            worker.attempt = Attempt.STARTED;
            LOG.info("Handycam telemetry snapshot collected");
            Transport.Response response = transport.post(endpoint, snapshot);
            int status = response.status();
            if (status >= 200 && status < 300) {
                LOG.info("Handycam telemetry snapshot sent (HTTP {})", status);
                worker.attempt = Attempt.ACCEPTED;
            }
            return response;
        });
    }

    private enum Attempt { NONE, STARTED, ACCEPTED }

    private static final class DeliveryWorker implements Worker {
        private final Worker delegate = new Worker.Scheduled();
        private final Clock clock;
        private boolean stopped;
        private boolean previouslyEnabled = true;
        private Attempt attempt = Attempt.NONE;

        DeliveryWorker(Clock clock) {
            this.clock = clock;
        }

        synchronized boolean checkEnabled(boolean enabled) {
            if (previouslyEnabled != enabled) {
                previouslyEnabled = enabled;
                LOG.info("Handycam telemetry {} in settings", enabled ? "enabled" : "disabled");
            }
            return enabled;
        }

        @Override
        public synchronized void schedule(Runnable task, Duration delay) {
            if (stopped) {
                return;
            }
            if (previouslyEnabled && attempt != Attempt.ACCEPTED && !delay.isZero() && !delay.equals(DISABLED_RECHECK)) {
                String reason = attempt == Attempt.STARTED ? "delivery failed, retry" : "delivery deferred, next check";
                LOG.info("Handycam telemetry {} at {}", reason, clock.instant().plus(delay).truncatedTo(ChronoUnit.SECONDS));
            }
            delegate.schedule(() -> {
                attempt = Attempt.NONE;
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
