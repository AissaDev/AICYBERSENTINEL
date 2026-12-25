package org.aicybersentinel.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.aicybersentinel.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
public class SecurityEventController {
    private final SecurityEventService eventService;
    private final ObjectMapper objectMapper;

    public SecurityEventController(SecurityEventService eventService, ObjectMapper objectMapper) {
        this.eventService = eventService;
        this.objectMapper = objectMapper;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public SecurityEventResponse submit(
            @RequestHeader("X-Agent-Id") String agentId,
            @RequestHeader("X-Agent-Timestamp") String timestamp,
            @RequestHeader("X-Agent-Nonce") String nonce,
            @RequestHeader("X-Agent-Signature") String signature,
            @RequestBody String rawBody) {
        if (rawBody == null || rawBody.getBytes(StandardCharsets.UTF_8).length > 16384) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Event payload exceeds 16 KiB");
        }
        try {
            SubmitSecurityEventRequest request = objectMapper.readValue(rawBody, SubmitSecurityEventRequest.class);
            if (request.eventType() == null || !request.eventType().matches("[A-Z][A-Z0-9_]{1,79}")
                    || request.occurredAt() == null
                    || request.severity() == null
                    || !request.severity().matches("INFO|WARN|HIGH|CRITICAL")
                    || (request.resourceReference() != null && !request.resourceReference().matches("[A-Za-z0-9._:/-]{1,200}"))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Event payload validation failed");
            }
            return eventService.accept(agentId, timestamp, nonce, signature, rawBody, request);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Event payload is invalid");
        }
    }
}
