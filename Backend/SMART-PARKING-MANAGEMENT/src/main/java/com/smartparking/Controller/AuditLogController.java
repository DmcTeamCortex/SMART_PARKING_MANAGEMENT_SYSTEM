package com.smartparking.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartparking.DTO.ApiResponse;
import com.smartparking.Entity.AuditLog;
import com.smartparking.Service.AuditLogService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class AuditLogController {


    private final AuditLogService auditLogService;

    @PostMapping
    public ResponseEntity<ApiResponse<AuditLog>> createLog(
            @RequestParam(required = false) Long userId,
            @RequestParam String action,
            @RequestParam String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String ipAddress) {

        AuditLog log = auditLogService.createLog(
                userId, action, entityType, entityId, description, ipAddress);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(log));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllLogs() {

        return ResponseEntity.ok(
                ApiResponse.success(auditLogService.getAllLogs()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.success(auditLogService.getLogsByUser(userId)));
    }

    @GetMapping("/action")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByAction(
            @RequestParam String action) {

        return ResponseEntity.ok(
                ApiResponse.success(auditLogService.getLogsByAction(action)));
    }

    @GetMapping("/entity")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByEntityType(
            @RequestParam String entityType) {

        return ResponseEntity.ok(
                ApiResponse.success(auditLogService.getLogsByEntityType(entityType)));
    }
}
