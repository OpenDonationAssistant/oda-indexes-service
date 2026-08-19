package io.github.opendonationassistant.contributions.commands;

import io.github.opendonationassistant.commons.micronaut.BaseController;
import io.github.opendonationassistant.contributions.index.IndexRepository;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.authentication.Authentication;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Controller
public class DeleteIndex extends BaseController implements DeleteIndexApi {

  private final IndexRepository repository;
  private final Map<String, HistoryItemEvent> historyItems;

  @Inject
  public DeleteIndex(
    IndexRepository repository,
    Map<String, HistoryItemEvent> historyItems
  ) {
    this.repository = repository;
    this.historyItems = historyItems;
  }

  @Override
  public CompletableFuture<HttpResponse<Void>> deleteIndex(
    Authentication auth,
    @QueryValue String id
  ) {
    var ownerId = getOwnerId(auth);
    if (ownerId.isEmpty()) {
      return CompletableFuture.completedFuture(HttpResponse.unauthorized());
    }
    return CompletableFuture.supplyAsync(() -> {
      repository.findById(id).ifPresent(index -> index.delete());
      // TODO clear historyItems by index id
      return HttpResponse.ok();
    });
  }
}
