package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RegisterAgentRequest(
        @NotBlank @Size(max = 120) String displayName,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._:-]{1,160}") String operatorReference,
        @NotBlank @Size(max = 512) String publicKeyBase64,
        @NotEmpty @Size(max = 30)
        List<@NotBlank @Size(max = 80) @Pattern(regexp = "[a-z][a-z0-9._:-]{1,79}") String> capabilities) {
}
