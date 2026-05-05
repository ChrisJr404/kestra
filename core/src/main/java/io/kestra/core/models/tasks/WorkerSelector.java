package io.kestra.core.models.tasks;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Routing requirements for a Flow, Task, or Trigger.
 *
 * <p>{@code tags} drive tag-based routing to a matching Worker Queue. {@code fallback}
 * defines the resolver's behavior when no Worker Queue matches — see
 * {@link WorkerQueueFallback}.
 *
 * @param tags     the required tags (case-insensitive, charset {@code [a-z0-9_]+}, max 64 chars, max 20 entries)
 * @param fallback the strategy when no Worker Queue matches; null is treated as {@link WorkerQueueFallback#FAIL}
 */
public record WorkerSelector(
    @Size(max = 20)
    @Schema(description = "Required tags used to route to a matching Worker Queue. " +
        "Case-insensitive, [a-z0-9_]+, max 64 chars per tag, max 20 tags.")
    List<@Pattern(regexp = "^[a-z0-9_]+$") @Size(max = 64) String> tags,

    @Schema(description = "Behavior when no Worker Queue matches the tags. Defaults to FAIL when null.")
    WorkerQueueFallback fallback
) {
    @AssertTrue(message = "fallback can only be set when tags is non-empty")
    @JsonIgnore
    public boolean isFallbackOnlyWithTags() {
        return fallback == null || (tags != null && !tags.isEmpty());
    }
}
