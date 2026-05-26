package io.github.opendonationassistant.contributions.index;

import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

@Singleton
public class Indexes {

  private final Map<String, HistoryItemEvent> historyItems;

  @Inject
  public Indexes(Map<String, HistoryItemEvent> historyItems) {
    this.historyItems = historyItems;
  }

  public Optional<Index> find(String recipientId) {
    return find(recipientId, null, null);
  }

  public Optional<Index> find(
    String recipientId,
    @Nullable Instant from,
    @Nullable Instant to
  ) {
    return Optional.ofNullable(recipientId)
      .filter(id -> !id.isEmpty())
      .map(id -> new Index(new IndexData(id), historyItems, from, to));
  }
}
