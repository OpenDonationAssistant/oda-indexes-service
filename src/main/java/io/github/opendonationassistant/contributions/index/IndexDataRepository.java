package io.github.opendonationassistant.contributions.index;

import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface IndexDataRepository extends CrudRepository<IndexData, String> {
  List<IndexData> findByRecipientId(String recipientId);

  List<IndexData> findByWidgetId(String widgetId);

  List<IndexData> findByRecipientIdAndWidgetId(
    String recipientId,
    String widgetId
  );
}
