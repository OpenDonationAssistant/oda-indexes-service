package io.github.opendonationassistant.contributions.index;

import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.data.annotation.MappedProperty;
import io.micronaut.data.model.DataType;
import io.micronaut.serde.annotation.Serdeable;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Serdeable
@MappedEntity("index_data")
public record IndexData(
  @Id @MappedProperty(type = DataType.UUID) String id,
  @MappedProperty(type = DataType.UUID) String widgetId,
  @MappedProperty(type = DataType.UUID) String recipientId,
  @Nullable
  @MappedProperty(value = "from_date", type = DataType.TIMESTAMP)
  Instant from,
  @Nullable
  @MappedProperty(value = "to_date", type = DataType.TIMESTAMP)
  Instant to,
  @Nullable Long period,
  @Nullable String periodType,
  boolean deleted
) {}
