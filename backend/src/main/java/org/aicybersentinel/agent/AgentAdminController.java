package org.aicybersentinel.agent;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.aicybersentinel.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/agents")
public class AgentAdminController {
    private final AgentService agentService;
    private final String adminApiKey;

    public AgentAdminController(AgentService agentService,
                                @Value("${aicybersentinel.admin.api-key:}") String adminApiKey) {
        this.agentService = agentService;
        this.adminApiKey = adminApiKey;
    }

    @PatchMapping("/{agentId}/status")
    public AgentResponse changeStatus(@PathVariable String agentId,
                                      @RequestHeader("X-Admin-Key") String suppliedKey,
                                      @Valid @RequestBody ChangeAgentStatusRequest request) {
        if (adminApiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Administrative API is not configured");
        }
        boolean matches = MessageDigest.isEqual(
                adminApiKey.getBytes(StandardCharsets.UTF_8),
                suppliedKey.getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid administrative credential");
        }
        return agentService.changeStatus(agentId, request.status());
    }
}
