/*
 * Copyright 2026 interactive instruments GmbH
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package de.ii.xtraplatform.xtralink.domain;

import de.ii.xtralink.jobs.JobProgress;
import de.ii.xtralink.jobs.PartialJobConfiguration;
import de.ii.xtralink.jobs.ProgressUpdate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.immutables.value.Value;

/**
 * Definition of a partial job to push, with defaults for everything optional. It is the only place
 * that calls the canonical constructor of the generated {@link PartialJobConfiguration} record.
 */
@Value.Immutable
public interface PartialJobDefinition {

  String getKind();

  int getPriority();

  String getPartOf();

  /** Serialized to a map with {@link Jobs#DEFAULT_MAPPER}. */
  @Value.Default
  default Object getContext() {
    return Map.of();
  }

  @Value.Default
  default int getProgressTotal() {
    return 0;
  }

  List<ProgressUpdate> getProgressUpdates();

  Optional<Integer> getSequence();

  default PartialJobConfiguration toConfiguration() {
    return new PartialJobConfiguration(
        getKind(),
        getPriority(),
        getPartOf(),
        new JobProgress(0, getProgressTotal(), 0, null),
        getProgressUpdates(),
        getSequence(),
        Jobs.toMap(getContext()));
  }
}
