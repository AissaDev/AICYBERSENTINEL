package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyAgentRequest(
        @NotBlank @Size(max = 256) String signatureBase64) {
}
