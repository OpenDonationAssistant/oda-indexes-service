package io.github.opendonationassistant.contributions.listener.handlers;

import io.github.opendonationassistant.events.AbstractMessageHandler;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.util.Map;

@Singleton
public class HistoryItemEventHandler
  extends AbstractMessageHandler<HistoryItemEvent> {

  private final Map<String, HistoryItemEvent> historyItems;

  @Inject
  public HistoryItemEventHandler(
    ObjectMapper mapper,
    Map<String, HistoryItemEvent> historyItems
  ) {
    super(mapper);
    this.historyItems = historyItems;
  }

  @Override
  public void handle(HistoryItemEvent event) throws IOException {
    historyItems.put(event.id(), event);
  }
}
