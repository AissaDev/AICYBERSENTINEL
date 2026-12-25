package org.aicybersentinel.agent;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.aicybersentinel.audit.AuditEventResponse;
import org.aicybersentinel.alert.DetectionService;
import org.aicybersentinel.alert.SecurityAlertResponse;
import org.aicybersentinel.audit.AuditService;
import org.aicybersentinel.event.SecurityEventResponse;
import org.aicybersentinel.event.SecurityEventService;
import org.aicybersentinel.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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
    private final AuditService auditService;
    private final SecurityEventService eventService;
    private final DetectionService detectionService;
    private final String adminApiKey;

    public AgentAdminController(AgentService agentService, AuditService auditService,
                                SecurityEventService eventService, DetectionService detectionService,
                                @Value("${aicybersentinel.admin.api-key:}") String adminApiKey) {
        this.agentService = agentService;
        this.auditService = auditService;
        this.eventService = eventService;
        this.detectionService = detectionService;
        this.adminApiKey = adminApiKey;
    }

    @GetMapping
    public List<AgentResponse> agents(@RequestHeader("X-Admin-Key") String suppliedKey) {
        requireAdmin(suppliedKey);
        return agentService.findRecent();
    }

    @GetMapping("/alerts")
    public List<SecurityAlertResponse> recentAlerts(@RequestHeader("X-Admin-Key") String suppliedKey) {
        requireAdmin(suppliedKey);
        return detectionService.findRecent();
    }

    @PatchMapping("/{agentId}/status")
    public AgentResponse changeStatus(@PathVariable String agentId,
                                      @RequestHeader("X-Admin-Key") String suppliedKey,
                                      @Valid @RequestBody ChangeAgentStatusRequest request) {
        requireAdmin(suppliedKey);
        return agentService.changeStatus(agentId, request.status());
    }

    @PatchMapping("/{agentId}/capabilities")
    public AgentCapabilitiesResponse setCapabilities(
            @PathVariable String agentId,
            @RequestHeader("X-Admin-Key") String suppliedKey,
            @Valid @RequestBody SetAgentCapabilitiesRequest request) {
        requireAdmin(suppliedKey);
        return agentService.setGrantedCapabilities(agentId, request.grantedCapabilities());
    }

    @GetMapping("/{agentId}/audit")
    public List<AuditEventResponse> audit(@PathVariable String agentId,
                                          @RequestHeader("X-Admin-Key") String suppliedKey) {
        requireAdmin(suppliedKey);
        agentService.get(agentId);
        return auditService.findForAgent(agentId);
    }

    @GetMapping("/{agentId}/events")
    public List<SecurityEventResponse> events(@PathVariable String agentId,
                                              @RequestHeader("X-Admin-Key") String suppliedKey) {
        requireAdmin(suppliedKey);
        return eventService.findForAgent(agentId);
    }

    @GetMapping("/{agentId}/alerts")
    public List<SecurityAlertResponse> alerts(@PathVariable String agentId,
                                              @RequestHeader("X-Admin-Key") String suppliedKey) {
        requireAdmin(suppliedKey);
        agentService.get(agentId);
        return detectionService.findForAgent(agentId);
    }

    private void requireAdmin(String suppliedKey) {
        if (adminApiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Administrative API is not configured");
        }
        boolean matches = MessageDigest.isEqual(adminApiKey.getBytes(StandardCharsets.UTF_8),
                suppliedKey.getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid administrative credential");
        }
    }
}
