package org.aicybersentinel.agent;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentRepository extends JpaRepository<Agent, String> {
    List<Agent> findTop100ByOrderByCreatedAtDesc();
}
