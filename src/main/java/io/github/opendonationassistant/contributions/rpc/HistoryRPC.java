package io.github.opendonationassistant.contributions.rpc;

import io.micronaut.rabbitmq.annotation.Binding;
import io.micronaut.rabbitmq.annotation.RabbitClient;

/**
 * Client for the {@code rpc} RabbitMQ exchange. Routing key {@code
 * DumpHistoryRequest} matches the binding declared by oda-history-service in
 * its {@code rpc} exchange configuration.
 */
@RabbitClient("rpc")
public interface HistoryRPC {

  @Binding("DumpHistoryRequest")
  void dump(DumpHistoryRequest request);
}