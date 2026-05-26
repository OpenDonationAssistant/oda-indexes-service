package io.github.opendonationassistant.contributions.controller;

import io.github.opendonationassistant.commons.Amount;
import io.github.opendonationassistant.commons.micronaut.BaseController;
import io.github.opendonationassistant.contributions.index.Indexes;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Controller("/indexes")
public class ContributionsController extends BaseController {

  private final Indexes indexes;

  @Inject
  public ContributionsController(Indexes indexes) {
    this.indexes = indexes;
  }

  @Get
  @Secured(SecurityRule.IS_AUTHENTICATED)
  public HttpResponse<Map<String, Amount>> get(
    Authentication auth,
    @QueryValue("from") Optional<Instant> from,
    @QueryValue("to") Optional<Instant> to
  ) {
    var recipientId = getOwnerId(auth);
    if (recipientId.isEmpty()) {
      return HttpResponse.unauthorized();
    }
    return indexes
      .find(recipientId.get(), from.orElse(null), to.orElse(null))
      .map(index -> HttpResponse.ok(index.contributionsByNickname()))
      .orElseGet(() -> HttpResponse.ok(Map.of()));
  }
}
