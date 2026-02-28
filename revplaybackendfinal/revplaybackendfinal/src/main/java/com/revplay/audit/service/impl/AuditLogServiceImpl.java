package com.revplay.audit.service.impl;

import com.revplay.audit.service.AuditLogService;
import com.revplay.audit.dto.request.AuditLogRequest;
import com.revplay.audit.dto.response.AuditLogResponse;
import com.revplay.common.dto.PagedResponseDto;
import com.revplay.audit.entity.AdminAuditLog;
import com.revplay.audit.entity.AuditActionType;
import com.revplay.audit.entity.AuditEntityType;
import com.revplay.audit.mapper.AuditLogMapper;
import com.revplay.audit.repository.AdminAuditLogRepository;
import com.revplay.security.AuthContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Service for audit log operations.
 * Handles both internal log recording and filterable query access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AdminAuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;
    private final AuthContextUtil authContextUtil;

    /**
     * Persists an audit log entry. Called internally by services when
     * critical actions are performed, or via the internal API by other roles.
     *
     * @param request the audit log data
     * @return the saved audit log response
     */
    @Transactional
    public AuditLogResponse logAction(AuditLogRequest request) {
        AdminAuditLog log = auditLogMapper.toEntity(request);
        AdminAuditLog saved = auditLogRepository.save(log);
        return auditLogMapper.toResponse(saved);
    }

    /**
     * Convenience method for internal audit logging without returning a response.
     */
    @Transactional
    public void logInternal(AuditActionType action, Long performedBy, AuditEntityType entityType,
            Long entityId, String description) {
        AdminAuditLog auditLog = AdminAuditLog.builder()
                .action(action)
                .performedBy(performedBy)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .build();
        auditLogRepository.save(auditLog);
        log.info("Audit logged: action={}, entity={}/{}", action.name(), entityType.name(), entityId);
    }

    /**
     * Queries audit logs with optional filters.
     *
     * @param action      filter by action type (nullable)
     * @param performedBy filter by user ID (nullable)
     * @param entityType  filter by entity type (nullable)
     * @param from        start date string yyyy-MM-dd (nullable)
     * @param to          end date string yyyy-MM-dd (nullable)
     * @param page        page number (0-based)
     * @param size        page size
     * @return paginated audit log response
     */
    @Transactional(readOnly = true)
    public PagedResponseDto<AuditLogResponse> queryAuditLogs(
            String action, Long performedBy, String entityType,
            String from, String to, int page, int size) {
        authContextUtil.requireAdmin();

        LocalDateTime fromDateTime = from != null
                ? LocalDate.parse(from).atStartOfDay()
                : null;
        LocalDateTime toDateTime = to != null
                ? LocalDate.parse(to).atTime(LocalTime.MAX)
                : null;

        Pageable pageable = PageRequest.of(page, size);
        Page<AdminAuditLog> resultPage = auditLogRepository.findWithFilters(
                parseActionFilter(action),
                performedBy,
                parseEntityTypeFilter(entityType),
                fromDateTime,
                toDateTime,
                pageable);

        Page<AuditLogResponse> responsePage = resultPage.map(auditLogMapper::toResponse);
        return PagedResponseDto.of(responsePage);
    }

    private AuditActionType parseActionFilter(String action) {
        if (action == null || action.isBlank()) {
            return null;
        }
        try {
            return AuditActionType.valueOf(action.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid audit action filter: " + action);
        }
    }

    private AuditEntityType parseEntityTypeFilter(String entityType) {
        if (entityType == null || entityType.isBlank()) {
            return null;
        }
        try {
            return AuditEntityType.valueOf(entityType.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Invalid audit entity type filter: " + entityType);
        }
    }
}


