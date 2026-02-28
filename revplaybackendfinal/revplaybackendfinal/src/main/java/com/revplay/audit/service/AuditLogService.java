package com.revplay.audit.service;

import com.revplay.audit.dto.request.AuditLogRequest;
import com.revplay.audit.dto.response.AuditLogResponse;
import com.revplay.audit.entity.AuditActionType;
import com.revplay.audit.entity.AuditEntityType;
import com.revplay.common.dto.PagedResponseDto;

public interface AuditLogService {

    AuditLogResponse logAction(AuditLogRequest request);

    void logInternal(AuditActionType action, Long performedBy, AuditEntityType entityType, Long entityId, String description);

    PagedResponseDto<AuditLogResponse> queryAuditLogs(
            String action,
            Long performedBy,
            String entityType,
            String from,
            String to,
            int page,
            int size
    );
}


