package org.aicybersentinel.policy;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.aicybersentinel.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/api/v1/agents/{agentId}/authorize")
public class AgentAuthorizationController {
    private static final Pattern CAPABILITY = Pattern.compile("[a-z][a-z0-9._:-]{1,79}");
    private static final Pattern RESOURCE = Pattern.compile("[A-Za-z0-9._:/-]{1,200}");
    private final JsonMapper jsonMapper;
    private final AgentAuthorizationService authorizationService;

    public AgentAuthorizationController(JsonMapper jsonMapper, AgentAuthorizationService authorizationService) {
        this.jsonMapper = jsonMapper;
        this.authorizationService = authorizationService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AuthorizationResponse authorize(
            @PathVariable String agentId,
            @RequestHeader("X-Agent-Timestamp") String timestamp,
            @RequestHeader("X-Agent-Nonce") String nonce,
            @RequestHeader("X-Agent-Signature") String signature,
            @RequestBody String rawBody) {
        if (rawBody == null || rawBody.getBytes(StandardCharsets.UTF_8).length > 16 * 1024) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Authorization payload exceeds 16 KiB");
        }
        try {
            AuthorizeToolRequest request = jsonMapper.readValue(rawBody, AuthorizeToolRequest.class);
            if (request.capability() == null || !CAPABILITY.matcher(request.capability()).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid capability identifier");
            }
            if (request.resourceReference() != null
                    && !RESOURCE.matcher(request.resourceReference()).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid resource reference");
            }
            return authorizationService.authorize(agentId, timestamp, nonce, signature, rawBody, request);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid authorization request");
        }
    }
}
