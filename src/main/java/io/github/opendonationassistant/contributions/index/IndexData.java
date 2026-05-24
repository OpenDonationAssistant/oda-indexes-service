package io.github.opendonationassistant.contributions.index;

import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
@MappedEntity("contributions_index")
public record IndexData(@Id String recipientId) {}
