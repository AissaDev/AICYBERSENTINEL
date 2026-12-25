package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RegisterAgentRequest(
        @NotBlank @Size(max = 120) String displayName,
        @NotBlank @Size(max = 160) String operatorReference,
        @NotBlank @Size(max = 512) String publicKeyBase64,
        @NotEmpty @Size(max = 30) List<@NotBlank @Size(max = 80) String> capabilities) {
}
