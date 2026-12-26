package io.destinyos.api.controller;

import io.destinyos.api.dto.CompatibilityRequest;
import io.destinyos.api.dto.CompatibilityResponse;
import io.destinyos.api.dto.PartnerSearchResponse;
import io.destinyos.api.service.CompatibilityService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Two people side by side. POSTs, so birth details stay out of URLs and access logs. */
@RestController
@RequestMapping("/api/v1/compatibility")
public class CompatibilityController {

    private final CompatibilityService service;

    public CompatibilityController(CompatibilityService service) {
        this.service = service;
    }

    @PostMapping
    public CompatibilityResponse compare(@RequestBody CompatibilityRequest request) {
        return service.compare(request);
    }

    @PostMapping("/search")
    public PartnerSearchResponse search(@RequestBody CompatibilityRequest request) {
        return service.search(request);
    }
}
