package io.github.opendonationassistant.contributions.index;

import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface IndexDataRepository
  extends CrudRepository<IndexData, String> {}
