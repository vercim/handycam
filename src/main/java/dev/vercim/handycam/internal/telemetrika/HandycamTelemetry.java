package dev.vercim.handycam.internal.telemetrika;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.time.Clock;

public final class HandycamTelemetry {
    private static final Logger LOG = LogUtils.getLogger();

    private HandycamTelemetry() {}

    public static Telemetry build(Telemetry.Builder builder) {
        HttpTransport transport = new HttpTransport();
        return builder.build(Clock.systemUTC(), new Worker.Scheduled(), (endpoint, snapshot) -> {
            LOG.info("Handycam telemetry snapshot collected");
            Transport.Response response = transport.post(endpoint, snapshot);
            int status = response.status();
            if (status >= 200 && status < 300) {
                LOG.info("Handycam telemetry snapshot sent (HTTP {})", status);
            }
            return response;
        });
    }
}
