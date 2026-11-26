package com.safestep.platform.experimentation.interfaces.rest.resources;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** REST resource of a batch of usage events (at most 100 per request). */
public record UsageEventBatchResource(
    @NotEmpty @Size(max = 100) List<UsageEventResource> events) {}
