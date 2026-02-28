package com.revplay.role5.mapper;

import com.revplay.role5.dto.request.AuditLogRequest;
import com.revplay.role5.dto.response.AuditLogResponse;
import com.revplay.role5.entity.AdminAuditLog;
import com.revplay.role5.entity.AuditActionType;
import org.springframework.stereotype.Component;

/**
 * Mapper between AdminAuditLog entity and its DTOs.
 */
@Component
public class AuditLogMapper {

    /**
     * Converts an AuditLogRequest to an AdminAuditLog entity.
     */
    public AdminAuditLog toEntity(AuditLogRequest request) {
        return AdminAuditLog.builder()
                .action(parseAction(request.getAction()))
                .performedBy(request.getPerformedBy())
                .entityType(request.getEntityType().toUpperCase())
                .entityId(request.getEntityId())
                .description(request.getDescription())
                .build();
    }

    /**
     * Converts an AdminAuditLog entity to a response DTO.
     */
    public AuditLogResponse toResponse(AdminAuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .action(log.getAction() != null ? log.getAction().name() : null)
                .performedBy(log.getPerformedBy())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .description(log.getDescription())
                .timestamp(log.getTimestamp())
                .build();
    }

    private AuditActionType parseAction(String action) {
        try {
            return AuditActionType.valueOf(action.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid audit action: " + action);
        }
    }
}
