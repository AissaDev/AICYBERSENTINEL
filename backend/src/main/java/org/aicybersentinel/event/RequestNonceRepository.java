package org.aicybersentinel.event;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestNonceRepository extends JpaRepository<RequestNonce, String> {
    boolean existsByAgentIdAndNonce(String agentId, String nonce);
}
