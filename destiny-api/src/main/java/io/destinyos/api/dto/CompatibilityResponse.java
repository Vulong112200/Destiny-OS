package io.destinyos.api.dto;

import io.destinyos.scenario.compat.Compatibility;

import java.util.List;

/** @param own what each person's own charts say about themselves in this kind of relation, in the order asked */
public record CompatibilityResponse(Compatibility.Result result, List<Own> own) {

    public record Own(String name, List<PartnerSearchResponse.Passage> readings) {
    }
}
