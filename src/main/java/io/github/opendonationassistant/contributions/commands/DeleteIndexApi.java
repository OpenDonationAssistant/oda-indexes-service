package io.github.opendonationassistant.contributions.commands;

import java.util.concurrent.CompletableFuture;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

public interface DeleteIndexApi {

  @Operation(
    summary = "Delete index",
    description = "Marks an index as deleted and clears the cache"
  )
  @ApiResponse(responseCode = "200", description = "Index deleted successfully")
  @ApiResponse(responseCode = "401", description = "Unauthorized")
  @Post("/indexes/commands/delete")
  @Secured(SecurityRule.IS_AUTHENTICATED)
  CompletableFuture<HttpResponse<Void>> deleteIndex(
    Authentication auth,
    @QueryValue String id
  );
}
