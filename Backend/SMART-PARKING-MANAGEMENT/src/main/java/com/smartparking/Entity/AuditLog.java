package com.smartparking.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "audit_id")
	    private Long auditId;

	    @ManyToOne
	    @JoinColumn(name = "user_id")
	    private User user;

	    @Column(name = "action", length = 100, nullable = false)
	    private String action;

	    @Column(name = "entity_type", length = 50)
	    private String entityType;

	    @Column(name = "entity_id")
	    private Long entityId;

	    @Column(name = "description", columnDefinition = "TEXT")
	    private String description;

	    @Column(name = "ip_address", length = 45)
	    private String ipAddress;

	    @Column(name = "created_at", insertable = false, updatable = false)
	    private LocalDateTime createdAt;
}
