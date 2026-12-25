package com.edumanage.common.audit;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final JdbcTemplate jdbcTemplate;

    public void record(
            UUID tenantId,
            String actorEmail,
            String actorRole,
            String action,
            String entityType,
            String entityId,
            String summary,
            String metadataJson
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO audit_logs
                    (tenant_id, actor_email, actor_role, action, entity_type, entity_id, summary, metadata_json)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                tenantId,
                actorEmail,
                actorRole,
                action,
                entityType,
                entityId,
                summary,
                metadataJson
        );
    }
}