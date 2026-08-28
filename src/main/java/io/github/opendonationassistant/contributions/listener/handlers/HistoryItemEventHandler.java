package io.github.opendonationassistant.contributions.listener.handlers;

import io.github.opendonationassistant.contributions.index.IndexData;
import io.github.opendonationassistant.contributions.index.IndexDataRepository;
import io.github.opendonationassistant.events.AbstractMessageHandler;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.infinispan.client.hotrod.RemoteCache;
import org.jspecify.annotations.Nullable;

@Singleton
public class HistoryItemEventHandler
  extends AbstractMessageHandler<HistoryItemEvent> {

  private final Map<String, HistoryItemEvent> historyItems;
  private final IndexDataRepository indexes;

  @Inject
  public HistoryItemEventHandler(
    ObjectMapper mapper,
    Map<String, HistoryItemEvent> historyItems,
    IndexDataRepository indexes
  ) {
    super(mapper);
    this.historyItems = historyItems;
    this.indexes = indexes;
  }

  @Override
  public void handle(HistoryItemEvent event) throws IOException {
    indexes
      .findByRecipientId(event.recipientId())
      .stream()
      .findFirst()
      .ifPresent(index -> cache(event, index));
  }

  private void cache(HistoryItemEvent event, IndexData index) {
    var period = index.period();
    if (period == null) {
      historyItems.put(event.id(), event);
      return;
    }
    var lifespan = toSeconds(period, index.periodType());
    if (historyItems instanceof RemoteCache<?, ?> remoteCache) {
      @SuppressWarnings("unchecked")
      var cache = (RemoteCache<String, HistoryItemEvent>) remoteCache;
      cache.put(event.id(), event, lifespan, TimeUnit.SECONDS);
    } else {
      historyItems.put(event.id(), event);
    }
  }

  private static long toSeconds(long period, @Nullable String periodType) {
    if (periodType == null) {
      return period;
    }
    return switch (periodType.toLowerCase(Locale.ROOT)) {
      case "second", "seconds", "sec" -> period;
      case "minute", "minutes", "min" -> period * 60;
      case "hour", "hours", "hr" -> period * 3600;
      case "day", "days" -> period * 86400;
      case "week", "weeks" -> period * 604800;
      case "month", "months" -> period * 2592000;
      case "year", "years" -> period * 31536000;
      default -> period;
    };
  }
}
