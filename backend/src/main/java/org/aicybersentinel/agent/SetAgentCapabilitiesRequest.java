package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SetAgentCapabilitiesRequest(
        @NotEmpty @Size(max = 30)
        List<@Pattern(regexp = "[a-z][a-z0-9._:-]{1,79}") String> grantedCapabilities) {
}
