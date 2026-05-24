package io.github.opendonationassistant.contributions.cache;

import io.github.opendonationassistant.SerdeableEntryMarshaller;
import io.github.opendonationassistant.events.history.event.HistoryItemEvent;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Requires;
import java.util.HashMap;
import java.util.Map;
import org.infinispan.client.hotrod.DataFormat;
import org.infinispan.client.hotrod.RemoteCacheManager;
import org.infinispan.commons.marshall.UTF8StringMarshaller;

@Factory
public class HistoryItemsCacheConfiguration {

  public static final String CACHE_NAME = "contributions-history";

  @Bean
  @Requires(env = "standalone")
  public Map<String, HistoryItemEvent> historyItemsCache(
    RemoteCacheManager cacheManager
  ) {
    return cacheManager
      .getCache(CACHE_NAME)
      .withDataFormat(
        DataFormat.builder()
          .keyMarshaller(new UTF8StringMarshaller())
          .valueMarshaller(new SerdeableEntryMarshaller(HistoryItemEvent.class))
          .build()
      );
  }

  @Bean
  @Requires(env = "allinone")
  public Map<String, HistoryItemEvent> historyItemsCache() {
    return new HashMap<>();
  }
}
