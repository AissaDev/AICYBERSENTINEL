package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SetAgentCapabilitiesRequest(
        @NotNull @Size(max = 30)
        List<@NotBlank @Size(max = 80) @Pattern(regexp = "[a-z][a-z0-9._:-]{1,79}") String> grantedCapabilities) {
}
