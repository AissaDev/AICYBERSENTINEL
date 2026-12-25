package org.aicybersentinel.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record SubmitSecurityEventRequest(
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,79}") String eventType,
        @NotNull Instant occurredAt,
        @NotBlank @Pattern(regexp = "INFO|WARN|HIGH|CRITICAL") String severity,
        @Pattern(regexp = "[A-Za-z0-9._:/-]{1,200}") @Size(max = 200) String resourceReference) {
}
