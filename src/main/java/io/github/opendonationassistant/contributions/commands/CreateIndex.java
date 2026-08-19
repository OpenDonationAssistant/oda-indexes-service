package io.github.opendonationassistant.contributions.commands;

import io.github.opendonationassistant.commons.micronaut.BaseController;
import io.github.opendonationassistant.contributions.index.IndexData;
import io.github.opendonationassistant.contributions.index.IndexRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.security.authentication.Authentication;
import jakarta.inject.Inject;
import java.util.concurrent.CompletableFuture;

@Controller
public class CreateIndex extends BaseController implements CreateIndexApi {

  private final IndexRepository repository;

  @Inject
  public CreateIndex(IndexRepository repository) {
    this.repository = repository;
  }

  @Override
  public CompletableFuture<HttpResponse<IndexData>> createIndex(
    Authentication auth,
    @Body CreateIndexCommand command
  ) {
    var ownerId = getOwnerId(auth);
    if (ownerId.isEmpty()) {
      return CompletableFuture.completedFuture(HttpResponse.unauthorized());
    }
    return CompletableFuture.supplyAsync(() ->
      HttpResponse.ok(
        repository.create(
          ownerId.get(),
          command.widgetId(),
          command.from(),
          command.to(),
          command.period(),
          command.periodType()
        )
      )
    );
  }
}
