package io.github.opendonationassistant.contributions.controller;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.commons.micronaut.BaseController;
import io.github.opendonationassistant.contributions.index.IndexRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.Optional;

@Controller("/indexes")
public class ContributionsController extends BaseController {

  private final IndexRepository indexes;

  @Inject
  public ContributionsController(IndexRepository indexes) {
    this.indexes = indexes;
  }

  @Get
  @Secured(SecurityRule.IS_AUTHENTICATED)
  public HttpResponse<Map<String, Amount>> get(
    Authentication auth,
    @QueryValue Optional<String> widgetId
  ) {
    var recipientId = getOwnerId(auth);
    if (recipientId.isEmpty() || widgetId.isEmpty()) {
      return HttpResponse.unauthorized();
    }
    return indexes
      .findByRecipientAndWidget(recipientId.get(), widgetId.get())
      .findFirst()
      .map(index -> HttpResponse.ok(index.contributionsByNickname()))
      .orElseGet(() -> HttpResponse.ok(Map.of()));
  }
}
