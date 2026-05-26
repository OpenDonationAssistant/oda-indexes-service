package io.github.opendonationassistant.contributions.index;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import java.time.Instant;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

public class Index {

  private final IndexData data;
  private final Map<String, HistoryItemEvent> historyItems;
  private final @Nullable Instant from;
  private final @Nullable Instant to;

  public Index(IndexData data, Map<String, HistoryItemEvent> historyItems) {
    this(data, historyItems, null, null);
  }

  public Index(
    IndexData data,
    Map<String, HistoryItemEvent> historyItems,
    @Nullable Instant from,
    @Nullable Instant to
  ) {
    this.data = data;
    this.historyItems = historyItems;
    this.from = from;
    this.to = to;
  }

  public IndexData data() {
    return data;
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
          from == null || (item.timestamp() != null && !item.timestamp().isBefore(from))
      )
      .filter(
        item ->
          to == null || (item.timestamp() != null && !item.timestamp().isAfter(to))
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
}
