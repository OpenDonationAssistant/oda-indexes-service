package io.github.opendonationassistant.contributions.index;

import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Map;
import java.util.stream.Stream;

@Singleton
public class IndexRepository {

  private final IndexDataRepository repository;
  private final Map<String, HistoryItemEvent> historyItems;

  @Inject
  public IndexRepository(
    IndexDataRepository repository,
    Map<String, HistoryItemEvent> historyItems
  ) {
    this.repository = repository;
    this.historyItems = historyItems;
  }

  public Stream<Index> findByRecipientAndWidget(
    String recipientId,
    String widgetId
  ) {
    return repository
      .findByRecipientIdAndWidgetId(recipientId, widgetId)
      .stream()
      .map(data -> new Index(data, historyItems));
  }
}
