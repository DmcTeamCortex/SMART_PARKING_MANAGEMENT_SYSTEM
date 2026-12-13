package com.smartparking.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.smartparking.Entity.AuditLog;
import com.smartparking.Entity.User;
import com.smartparking.Repository.AuditLogRepo;
import com.smartparking.Repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditLogService {
	 private final AuditLogRepo auditLogRepo;
	    private final UserRepo userRepo;

	    // Create Audit Log
	    @Transactional(propagation = Propagation.REQUIRES_NEW)
	    public AuditLog createLog(
	            Long userId,
	            String action,
	            String entityType,
	            Long entityId,
	            String description,
	            String ipAddress) {

	        if (action == null || action.isBlank()) {
	            throw new IllegalArgumentException("Audit action is required");
	        }

	        if (entityType == null || entityType.isBlank()) {
	            throw new IllegalArgumentException("Audit entityType is required");
	        }

	        AuditLog log = new AuditLog();

	        if (userId != null) {
	            User user = userRepo.findById(userId)
	                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

	            log.setUser(user);
	        }

	        log.setAction(action.trim().toUpperCase());
	        log.setEntityType(entityType.trim().toUpperCase());
	        log.setEntityId(entityId);
	        log.setDescription(
	                description == null || description.isBlank()
	                        ? null : description.trim());

	        log.setIpAddress(
	                ipAddress == null || ipAddress.isBlank()
	                        ? null : ipAddress.trim());

	        return auditLogRepo.save(log);
	    }

	    // Get All Audit Logs
	    @Transactional(readOnly = true)
	    public List<AuditLog> getAllLogs() {
	        return auditLogRepo.findAllByOrderByCreatedAtDesc();
	    }

	    // Get Logs By User
	    @Transactional(readOnly = true)
	    public List<AuditLog> getLogsByUser(Long userId) {

	        if (userId == null) {
	            throw new IllegalArgumentException("User ID is required");
	        }

	        return auditLogRepo.findByUser_UserId(userId);
	    }

	    // Get Logs By Action
	    @Transactional(readOnly = true)
	    public List<AuditLog> getLogsByAction(String action) {

	        if (action == null || action.isBlank()) {
	            return getAllLogs();
	        }

	        return auditLogRepo.findByAction(action.trim().toUpperCase());
	    }

	    // Get Logs By Entity Type
	    @Transactional(readOnly = true)
	    public List<AuditLog> getLogsByEntityType(String entityType) {

	        if (entityType == null || entityType.isBlank()) {
	            return getAllLogs();
	        }

	        return auditLogRepo.findByEntityType(entityType.trim().toUpperCase());
	    }
}
