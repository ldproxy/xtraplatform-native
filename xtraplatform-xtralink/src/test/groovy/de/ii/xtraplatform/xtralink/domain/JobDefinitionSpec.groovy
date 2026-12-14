/*
 * Copyright 2026 interactive instruments GmbH
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package de.ii.xtraplatform.xtralink.domain

import de.ii.xtralink.jobs.Identifiers.OnConflict
import de.ii.xtralink.jobs.Identifiers.ProgressOperation
import de.ii.xtralink.jobs.JobConfiguration
import de.ii.xtralink.jobs.JobProgress
import de.ii.xtralink.jobs.PartialJobConfiguration
import de.ii.xtralink.jobs.ProgressUpdate
import spock.lang.Specification

class JobDefinitionSpec extends Specification {

    // what the removed Jobs.create produced for the same input
    static JobConfiguration jobsCreate(Map<String, Object> progressDetails, List<String> partials, Optional<Integer> ttlSeconds) {
        return new JobConfiguration(
                "kind", 500, "label", " (description)",
                [name: "foo"], [entity: "bar"],
                new JobProgress(0, 0, 0, progressDetails),
                true, true, partials, false, [],
                ttlSeconds, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty())
    }

    def "a definition with defaults produces the configuration of Jobs.create"() {
        when:
        JobConfiguration configuration = new ImmutableJobDefinition.Builder()
                .kind("kind")
                .priority(500)
                .label("label")
                .description(" (description)")
                .inputs([name: "foo"])
                .context([entity: "bar"])
                .addPartials("kind:execute")
                .ttlSeconds(3600)
                .build()
                .toConfiguration()

        then:
        configuration == jobsCreate(null, ["kind:execute"], Optional.of(3600))
    }

    def "progress details are passed through"() {
        when:
        JobConfiguration configuration = new ImmutableJobDefinition.Builder()
                .kind("kind")
                .priority(500)
                .label("label")
                .description(" (description)")
                .inputs([name: "foo"])
                .context([entity: "bar"])
                .progressDetails([tileset: [total: 1]])
                .build()
                .toConfiguration()

        then:
        configuration == jobsCreate([tileset: [total: 1]], [], Optional.empty())
    }

    def "defaults of the optional attributes"() {
        when:
        JobConfiguration configuration = new ImmutableJobDefinition.Builder()
                .kind("kind")
                .label("label")
                .build()
                .toConfiguration()

        then:
        configuration.priority() == 1000
        configuration.description() == ""
        configuration.inputs() == [:]
        configuration.context() == [:]
        configuration.progress() == new JobProgress(0, 0, 0, null)
        configuration.setup()
        configuration.cleanup()
        !configuration.sequential()
        configuration.partials() == []
        configuration.followUps() == []
        configuration.exclusiveKey() == Optional.empty()
    }

    def "follow-ups are converted recursively"() {
        given:
        JobDefinition grandChild = new ImmutableJobDefinition.Builder().kind("grandchild").label("g").build()
        JobDefinition child = new ImmutableJobDefinition.Builder().kind("child").label("c").addFollowUps(grandChild).build()

        when:
        JobConfiguration configuration = new ImmutableJobDefinition.Builder()
                .kind("parent")
                .label("p")
                .addFollowUps(child)
                .exclusive(true)
                .exclusiveKey("key")
                .onConflict(OnConflict.skipNew)
                .carryOutputs(["out"])
                .build()
                .toConfiguration()

        then:
        configuration.followUps() == [child.toConfiguration()]
        configuration.followUps()[0].followUps() == [grandChild.toConfiguration()]
        configuration.exclusive() == Optional.of(true)
        configuration.exclusiveKey() == Optional.of("key")
        configuration.onConflict() == Optional.of(OnConflict.skipNew)
        configuration.carryOutputs() == Optional.of(["out"])
    }

    def "a partial definition produces the configuration of Jobs.createPartial"() {
        given:
        List<ProgressUpdate> updates = [new ProgressUpdate("tileset.current", ProgressOperation.ADD)]

        when:
        PartialJobConfiguration configuration = new ImmutablePartialJobDefinition.Builder()
                .kind("kind:partial")
                .priority(500)
                .partOf("job-id")
                .context([name: "foo"])
                .progressTotal(42)
                .progressUpdates(updates)
                .build()
                .toConfiguration()

        then:
        configuration == new PartialJobConfiguration(
                "kind:partial", 500, "job-id",
                new JobProgress(0, 42, 0, null),
                updates, Optional.empty(), [name: "foo"])
    }
}
