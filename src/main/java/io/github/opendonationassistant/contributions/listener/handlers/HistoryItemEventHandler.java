package io.github.opendonationassistant.contributions.listener.handlers;

import io.github.opendonationassistant.contributions.index.IndexRepository;
import io.github.opendonationassistant.events.AbstractMessageHandler;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;

@Singleton
public class HistoryItemEventHandler
  extends AbstractMessageHandler<HistoryItemEvent> {

  private final IndexRepository indexes;

  @Inject
  public HistoryItemEventHandler(ObjectMapper mapper, IndexRepository indexes) {
    super(mapper);
    this.indexes = indexes;
  }

  @Override
  public void handle(HistoryItemEvent event) throws IOException {
    indexes
      .findWithMaxPeriodByRecipientId(event.recipientId())
      .ifPresent(index -> index.put(event));
  }
}
