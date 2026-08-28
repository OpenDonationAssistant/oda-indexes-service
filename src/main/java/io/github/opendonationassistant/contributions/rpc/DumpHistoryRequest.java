package io.github.opendonationassistant.contributions.rpc;

import io.micronaut.serde.annotation.Serdeable;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * RPC payload consumed by oda-history-service
 * {@code DumpHistoryRequestHandler} (queue {@code history.dump}, routing key
 * {@code DumpHistoryRequest} on the {@code rpc} exchange). Asks the history
 * service to re-publish all history items of a recipient with timestamp
 * greater than or equal to {@code from}.
 */
@Serdeable
public record DumpHistoryRequest(
  String recipientId,
  @Nullable Instant from
) {}