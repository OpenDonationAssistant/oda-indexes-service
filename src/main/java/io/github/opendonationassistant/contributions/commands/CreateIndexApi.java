package io.github.opendonationassistant.contributions.commands;

import io.github.opendonationassistant.contributions.index.IndexData;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Post;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.rules.SecurityRule;
import io.micronaut.serde.annotation.Serdeable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.Nullable;

public interface CreateIndexApi {

  @Operation(
    summary = "Create index",
    description = "Creates a new index"
  )
  @RequestBody(
    content = @Content(
      schema = @Schema(implementation = CreateIndexCommand.class)
    )
  )
  @ApiResponse(
    responseCode = "200",
    description = "Index created successfully"
  )
  @ApiResponse(responseCode = "401", description = "Unauthorized")
  @Post("/indexes/commands/create")
  @Secured(SecurityRule.IS_AUTHENTICATED)
  CompletableFuture<HttpResponse<IndexData>> createIndex(
    Authentication auth,
    @Body CreateIndexCommand command
  );

  @Serdeable
  record CreateIndexCommand(
    String widgetId,
    @Nullable Instant from,
    @Nullable Instant to,
    @Nullable Long period,
    @Nullable String periodType
  ) {}
}
