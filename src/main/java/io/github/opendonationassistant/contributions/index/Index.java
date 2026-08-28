package io.github.opendonationassistant.contributions.index;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.infinispan.commons.api.BasicCache;
import org.jspecify.annotations.Nullable;

public class Index {

  private final IndexDataRepository repository;
  private final IndexData data;
  private final BasicCache<String, HistoryItemEvent> historyItems;

  public Index(
    IndexDataRepository repository,
    IndexData data,
    BasicCache<String, HistoryItemEvent> historyItems
  ) {
    this.repository = repository;
    this.data = data;
    this.historyItems = historyItems;
  }

  public IndexData data() {
    return data;
  }

  public void put(HistoryItemEvent event) {
    var period = data.period();
    if (period == null) {
      historyItems.put(event.id(), event);
    } else {
      historyItems.put(event.id(), event, period, TimeUnit.SECONDS);
    }
  }

  public void delete() {
    repository.update(markDeleted());
  }

  private IndexData markDeleted() {
    return new IndexData(
      data.id(),
      data.widgetId(),
      data.recipientId(),
      data.from(),
      data.to(),
      data.period(),
      data.periodType(),
      true
    );
  }

  public Map<String, Amount> contributionsByNickname() {
    return calculate(this::aggregateByNickname);
  }

  public Map<String, Amount> calculate(
    Function<Map<String, HistoryItemEvent>, Map<String, Amount>> aggregation
  ) {
    return aggregation.apply(historyItems);
  }

  private Map<String, Amount> aggregateByNickname(
    Map<String, HistoryItemEvent> items
  ) {
    return items
      .values()
      .stream()
      .filter(item -> data.recipientId().equals(item.recipientId()))
      .filter(item -> "payment".equals(item.type()))
      .filter(item -> item.nickname() != null && !item.nickname().isEmpty())
      .filter(item -> item.amount() != null)
      .filter(
        item ->
          data.from() == null ||
          (item.timestamp() != null && !item.timestamp().isBefore(data.from()))
      )
      .filter(
        item ->
          data.to() == null ||
          (item.timestamp() != null && !item.timestamp().isAfter(data.to()))
      )
      .collect(
        Collectors.toMap(
          HistoryItemEvent::nickname,
          HistoryItemEvent::amount,
          Index::sumAmounts
        )
      );
  }

  private static Amount sumAmounts(Amount left, Amount right) {
    return new Amount(
      left.getMajor() + right.getMajor(),
      left.getMinor() + right.getMinor(),
      right.getCurrency()
    );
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
