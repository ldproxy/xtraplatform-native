/*
 * Copyright 2026 interactive instruments GmbH
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package de.ii.xtraplatform.xtralink.domain;

import static de.ii.xtraplatform.base.domain.util.JacksonModules.DESERIALIZE_IMMUTABLE_BUILDER_NESTED;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.guava.GuavaModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.afterburner.AfterburnerModule;
import de.ii.xtralink.jobs.Identifiers.Status;
import de.ii.xtralink.jobs.Job;
import de.ii.xtralink.jobs.JobConfiguration;
import de.ii.xtralink.jobs.PartialJob;
import de.ii.xtralink.jobs.internal.JobListener;
import de.ii.xtraplatform.base.domain.JacksonProvider.IntervalMixin;
import de.ii.xtraplatform.xtralink.domain.JobContext.JobContextEntity;
import io.dropwizard.jackson.CaffeineModule;
import io.dropwizard.jackson.FuzzyEnumModule;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.threeten.extra.Interval;

public interface Jobs {

  // TODO: move to Jackson
  ObjectMapper DEFAULT_MAPPER =
      new ObjectMapper()
          .disable(SerializationFeature.INDENT_OUTPUT)
          .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .setSerializationInclusion(JsonInclude.Include.NON_ABSENT)
          .registerModule(new Jdk8Module())
          .registerModule(new GuavaModule())
          .registerModule(new CaffeineModule())
          .registerModule(new FuzzyEnumModule())
          .registerModule(new JavaTimeModule())
          .addMixIn(Interval.class, IntervalMixin.class)
          .setDefaultMergeable(false)
          .registerModule(new AfterburnerModule())
          .registerModule(DESERIALIZE_IMMUTABLE_BUILDER_NESTED);
  TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};
  String RESOURCE_TYPE = "jobs";

  static Map<String, Object> toMap(Object value) {
    try {
      byte[] bytes = DEFAULT_MAPPER.writeValueAsBytes(value);
      return DEFAULT_MAPPER.readValue(bytes, MAP_TYPE);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  Job push(JobConfiguration job, JobListener onChange);

  default Job push(JobConfiguration job) {
    return push(job, j -> {});
  }

  default Job push(JobDefinition job, JobListener onChange) {
    return push(job.toConfiguration(), onChange);
  }

  default Job push(JobDefinition job) {
    return push(job.toConfiguration());
  }

  CompletableFuture<Job> waitFor(String id);

  Optional<Job> get(String id);

  List<Job> list();

  List<PartialJob> taken();

  List<PartialJob> failed();

  default boolean isInProgress(String kind, String entity) {
    return list().stream()
        .anyMatch(
            job ->
                Objects.equals(job.kind(), kind)
                    && (job.status() == Status.ACCEPTED || job.status() == Status.RUNNING)
                    && Objects.equals(JobContextEntity.from(job.context()), entity));
  }

  boolean cancel(String id);

  boolean delete(String id);
}
