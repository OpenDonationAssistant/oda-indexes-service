package io.github.opendonationassistant.contributions.index;

import com.fasterxml.uuid.Generators;
import io.github.opendonationassistant.contributions.rpc.DumpHistoryRequest;
import io.github.opendonationassistant.contributions.rpc.HistoryRPC;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.infinispan.commons.api.BasicCache;
import org.jspecify.annotations.Nullable;

@Singleton
public class IndexRepository {

  private final IndexDataRepository repository;
  private final BasicCache<String, HistoryItemEvent> historyItems;
  private final HistoryRPC historyRPC;

  @Inject
  public IndexRepository(
    IndexDataRepository repository,
    BasicCache<String, HistoryItemEvent> historyItems,
    HistoryRPC historyRPC
  ) {
    this.repository = repository;
    this.historyItems = historyItems;
    this.historyRPC = historyRPC;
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
    historyRPC.dump(new DumpHistoryRequest(data.recipientId(), data.from()));
    return data;
  }

  public Optional<Index> findById(String id) {
    return repository.findById(id).map(this::convert);
  }

  public Optional<Index> findWithMaxPeriodByRecipientId(String recipientId) {
    return repository
      .findWithMaxPeriodByRecipientId(recipientId)
      .map(this::convert);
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

  public Stream<Index> findByRecipientId(String recipientId) {
    return repository
      .findByRecipientId(recipientId)
      .stream()
      .map(this::convert);
  }

  private Index convert(IndexData data) {
    return new Index(repository, data, historyItems);
  }
}
