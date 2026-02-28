package com.revplay.role5.service;

import com.revplay.role5.dto.request.AuditLogRequest;
import com.revplay.role5.dto.response.AuditLogResponse;
import com.revplay.role5.dto.response.PagedResponse;
import com.revplay.role5.entity.AdminAuditLog;
import com.revplay.role5.entity.AuditActionType;
import com.revplay.role5.mapper.AuditLogMapper;
import com.revplay.role5.repository.AdminAuditLogRepository;
import com.revplay.role5.util.AuthContextUtil;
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
public class AuditLogService {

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
    public void logInternal(String action, Long performedBy, String entityType,
            Long entityId, String description) {
        AdminAuditLog auditLog = AdminAuditLog.builder()
                .action(parseAction(action))
                .performedBy(performedBy)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .build();
        auditLogRepository.save(auditLog);
        log.info("Audit logged: action={}, entity={}/{}", action, entityType, entityId);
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
    public PagedResponse<AuditLogResponse> queryAuditLogs(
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
                entityType != null ? entityType.toUpperCase() : null,
                fromDateTime,
                toDateTime,
                pageable);

        Page<AuditLogResponse> responsePage = resultPage.map(auditLogMapper::toResponse);
        return PagedResponse.of(responsePage);
    }

    private AuditActionType parseAction(String action) {
        try {
            return AuditActionType.valueOf(action.trim().toUpperCase());
        } catch (RuntimeException ex) {
            log.warn("Unknown audit action supplied for logging: {}", action);
            return AuditActionType.ADMIN_ACTION;
        }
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
}
