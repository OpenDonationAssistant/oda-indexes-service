package io.github.opendonationassistant.contributions.index;

import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import java.util.List;
import java.util.Optional;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface IndexDataRepository extends CrudRepository<IndexData, String> {
  List<IndexData> findByRecipientId(String recipientId);

  @Query(
    """
    SELECT * FROM index_data
    WHERE recipient_id = :recipientId
    ORDER BY period DESC
    LIMIT 1
    """
  )
  Optional<IndexData> findWithMaxPeriodByRecipientId(String recipientId);

  List<IndexData> findByWidgetId(String widgetId);

  List<IndexData> findByRecipientIdAndWidgetId(
    String recipientId,
    String widgetId
  );
}
