package io.github.opendonationassistant.contributions.index;

import com.fasterxml.uuid.Generators;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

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

  public IndexData create(
    String recipientId,
    String widgetId,
    @Nullable Instant from,
    @Nullable Instant to,
    @Nullable Long period,
    @Nullable String periodType
  ) {
    var id = Generators.timeBasedEpochGenerator().generate().toString();
    var data = new IndexData(
      id,
      widgetId,
      recipientId,
      from,
      to,
      period,
      periodType,
      false
    );
    repository.save(data);
    return data;
  }

  public Optional<Index> findById(String id) {
    return repository.findById(id).map(this::convert);
  }

  public Stream<Index> findByRecipientAndWidget(
    String recipientId,
    String widgetId
  ) {
    return repository
      .findByRecipientIdAndWidgetId(recipientId, widgetId)
      .stream()
      .map(this::convert);
  }

  private Index convert(IndexData data) {
    return new Index(repository, data, historyItems);
  }
}
