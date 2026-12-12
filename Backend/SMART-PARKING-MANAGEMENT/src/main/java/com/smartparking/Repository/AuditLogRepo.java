package com.smartparking.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartparking.Entity.AuditLog;

@Repository
public interface AuditLogRepo extends JpaRepository<AuditLog,Long> {
	
	List<AuditLog> findByUser_UserId(Long userId);

    List<AuditLog> findByAction(String action);

    List<AuditLog> findByEntityType(String entityType);

    List<AuditLog> findAllByOrderByCreatedAtDesc();
    
    //List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);

}
