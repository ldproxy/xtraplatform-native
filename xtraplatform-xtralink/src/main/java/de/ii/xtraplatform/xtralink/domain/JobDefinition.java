/*
 * Copyright 2026 interactive instruments GmbH
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package de.ii.xtraplatform.xtralink.domain;

import de.ii.xtralink.jobs.Identifiers.OnConflict;
import de.ii.xtralink.jobs.JobConfiguration;
import de.ii.xtralink.jobs.JobProgress;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.immutables.value.Value;

/**
 * Definition of a job to push, with defaults for everything optional. It is the only place that
 * calls the canonical constructor of the generated {@link JobConfiguration} record, so that new
 * fields in xtralink do not break the code that defines jobs.
 */
@Value.Immutable
public interface JobDefinition {

  String getKind();

  @Value.Default
  default int getPriority() {
    return 1000;
  }

  String getLabel();

  @Value.Default
  default String getDescription() {
    return "";
  }

  /** Serialized to a map with {@link Jobs#DEFAULT_MAPPER}. */
  @Value.Default
  default Object getInputs() {
    return Map.of();
  }

  /** Serialized to a map with {@link Jobs#DEFAULT_MAPPER}. */
  @Value.Default
  default Object getContext() {
    return Map.of();
  }

  Optional<Map<String, Object>> getProgressDetails();

  @Value.Default
  default boolean isSetup() {
    return true;
  }

  @Value.Default
  default boolean isCleanup() {
    return true;
  }

  List<String> getPartials();

  @Value.Default
  default boolean isSequential() {
    return false;
  }

  List<JobDefinition> getFollowUps();

  Optional<Integer> getTtlSeconds();

  Optional<Boolean> getExclusive();

  Optional<String> getExclusiveKey();

  Optional<OnConflict> getOnConflict();

  Optional<List<String>> getCarryOutputs();

  default JobConfiguration toConfiguration() {
    return new JobConfiguration(
        getKind(),
        getPriority(),
        getLabel(),
        getDescription(),
        Jobs.toMap(getInputs()),
        Jobs.toMap(getContext()),
        new JobProgress(0, 0, 0, getProgressDetails().orElse(null)),
        isSetup(),
        isCleanup(),
        getPartials(),
        isSequential(),
        getFollowUps().stream().map(JobDefinition::toConfiguration).toList(),
        getTtlSeconds(),
        getExclusive(),
        getOnConflict(),
        getCarryOutputs(),
        getExclusiveKey());
  }
}
